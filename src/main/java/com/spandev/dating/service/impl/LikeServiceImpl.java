package com.spandev.dating.service.impl;

import com.spandev.dating.dto.like.LikeRequestDto;
import com.spandev.dating.dto.like.WSLikeStatsDto;
import com.spandev.dating.entity.Likes;
import com.spandev.dating.entity.MutualLikes;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.AccessType;
import com.spandev.dating.exception.common.UnknownEventTypeException;
import com.spandev.dating.exception.user.IllegalLikeException;
import com.spandev.dating.model.KafkaMessage;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.LikeRepository;
import com.spandev.dating.repository.MutualLikesRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.service.iface.LikeService;
import com.spandev.dating.service.kafka.producer.KafkaProducerService;
import com.spandev.dating.service.util.CacheUtil;
import com.spandev.dating.service.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.*;
import static com.spandev.dating.constant.RedisKey.USER_LIKES_STATS;

@Slf4j
@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final KafkaProducerService kafkaService;

    private final MapperUtil mapperUtil;

    private final LikeRepository likeRepository;

    private final MutualLikesRepository mutualLikesRepository;

    private final RedisTemplate<String, String> redisTemplate;

    private final CacheUtil cacheUtil;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RecoveryStatusCache recoveryStatusCache;

    @Override
    public void processLike(LikeRequestDto requestDto, User currentUser) {

        checkIfOperationAllowed(requestDto, currentUser);

        String eventType = extractEventType(requestDto);
        String message = mapperUtil.objToJsonString(requestDto);
        KafkaMessage kafkaMessage = new KafkaMessage()
                .setEvent(eventType)
                .setMessage(message);

        kafkaService.sendObjectAsJson(USER_EVENTS_TOPIC, kafkaMessage);

        log.info("{} отправлен в Kafka: {} -> {}",
                eventType, requestDto.getFromUserUuid(), requestDto.getToUserUuid());
    }

    @Override
    public WSLikeStatsDto getLikeStats(User currentUser) {

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            return buildLikeStatsFromDB(currentUser);
        }

        UUID userUuid = currentUser.getUuidId();
        String key = USER_LIKES_STATS + userUuid;

        Map<Object, Object> entries;
        try {

            entries = redisTemplate.opsForHash().entries(key);
        } catch (Exception e) {

            log.debug("Ошибка! Redis недоступен. Переключаю флаг восстановления в TRUE");
            recoveryRepository.setRecoveryStatus(true);
            return buildLikeStatsFromDB(currentUser);
        }

        if (!entries.isEmpty()) {
            log.debug("Статистика получена из Redis для пользователя {}", userUuid);
            return buildLikeStatsFromRedis(entries);
        }

        log.debug("Статистика не найдена в Redis, загружаем из БД для {}", userUuid);
        WSLikeStatsDto dto = buildLikeStatsFromDB(currentUser);
        cacheUtil.saveUserStatsToRedis(userUuid, dto);

        return dto;
    }

    private WSLikeStatsDto buildLikeStatsFromRedis(Map<Object, Object> entries) {

        return new WSLikeStatsDto()
                .setTotalLikes(getIntFromRedis(entries, "totalLikes"))
                .setNewLikes(getIntFromRedis(entries, "newLikes"))
                .setTotalMutualLikes(getIntFromRedis(entries, "totalMutualLikes"))
                .setNewMutualLikes(getIntFromRedis(entries, "newMutualLikes"))
                .setILike(getIntFromRedis(entries, "iLike"));
    }

    private int getIntFromRedis(Map<Object, Object> entries, String key) {

        Object value = entries.get(key);
        return value != null ? Integer.parseInt(value.toString()) : 0;
    }

    private WSLikeStatsDto buildLikeStatsFromDB(User currentUser) {

        if(!AccessType.APP_USER.equals(currentUser.getAccessType())) return null;

        UUID userUuid = currentUser.getUuidId();
        Long userId = currentUser.getId();

        List<Likes> likesList = likeRepository.findAllByUserUuid(userUuid);
        List<MutualLikes> mutualLikes = mutualLikesRepository.findAllByUserUuid(userUuid);

        int totalLikes = 0;
        int newLikes = 0;
        int iLike = 0;

        for (Likes like : likesList) {
            if (like.getToUser().getUuidId().equals(userUuid)) {
                if (!like.isChecked()) {
                    newLikes++;
                }
                totalLikes++;
            } else if (like.getFromUser().getUuidId().equals(userUuid)) {
                iLike++;
            }
        }

        int newMutualLikes = 0;
        for (MutualLikes ml : mutualLikes) {
            boolean isFirst = ml.getFirstUser().getId().equals(userId);
            boolean isChecked = isFirst ? ml.isFirstChecked() : ml.isSecondChecked();
            if (!isChecked) newMutualLikes++;
        }

        log.debug("Статистика из БД для {}: totalLikes={}, newLikes={}, iLike={}, mutual={}",
                userUuid, totalLikes, newLikes, iLike, mutualLikes.size());

        return new WSLikeStatsDto()
                .setTotalLikes(totalLikes)
                .setNewLikes(newLikes)
                .setTotalMutualLikes(mutualLikes.size())
                .setNewMutualLikes(newMutualLikes)
                .setILike(iLike);
    }

    private void checkIfOperationAllowed(LikeRequestDto requestDto, User currentUser) {

        if (!currentUser.getUuidId().equals(requestDto.getFromUserUuid())) {
            log.error("Like/revokeLike запрещён! fromUser={}, currentUser={}",
                    requestDto.getFromUserUuid(), currentUser.getUuidId());
            throw new IllegalLikeException("Like/revokeLike от имени другого пользователя запрещён!");
        }

        if (currentUser.getUuidId().equals(requestDto.getToUserUuid())) {
            log.error("Like/revokeLike самому себе запрещён! userId={}", currentUser.getUuidId());
            throw new IllegalLikeException("Like/revokeLike самому себе запрещён!");
        }
    }

    private String extractEventType(LikeRequestDto requestDto) {

        String eventType = requestDto.getEventType();
        if (eventType == null || (!eventType.equals(LIKE_EVENT) && !eventType.equals(REVOKE_LIKE_EVENT))) {
            throw new UnknownEventTypeException();
        }

        return eventType;
    }
}