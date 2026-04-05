package com.spandev.dating.service.kafka.consumer;

import com.spandev.dating.dto.like.LikeRequestDto;
import com.spandev.dating.entity.Likes;
import com.spandev.dating.entity.MutualLikes;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.cacheRecovery.RedisTemplateRecovery;
import com.spandev.dating.enums.cacheRecovery.RedisOperation;
import com.spandev.dating.enums.cacheRecovery.RedisOpsFor;
import com.spandev.dating.events.LikeProcessedEvent;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.model.KafkaMessage;
import com.spandev.dating.repository.LikeRepository;
import com.spandev.dating.repository.MutualLikesRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.spandev.dating.constant.Constants.*;
import static com.spandev.dating.constant.RedisKey.USER_LIKES_SET;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserEventsKafkaConsumer {

    private final MapperUtil mapperUtil;

    private final LikeRepository likeRepository;

    private final UserRepository userRepository;

    private final RedisTemplate<String, String> redisTemplate;

    private final MutualLikesRepository mutualLikesRepository;

    private final ApplicationEventPublisher eventPublisher;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    @Value("${app.cache.like-ttl}")
    private Long likeTtl;

    @KafkaListener(
            topics = USER_EVENTS_TOPIC,
            containerFactory = "kafkaListenerStringContainerFactory"
    )
    @Transactional
    public void consumeNotification(ConsumerRecord<String, String> record, Acknowledgment ack) {

        try {
            String key = record.key();
            String value = record.value();

            KafkaMessage message = mapperUtil.objFromJsonString(value, KafkaMessage.class);
            handleMessage(message, key);

            ack.acknowledge();

        } catch (Exception e) {
            log.error("Ошибка при обработке уведомления", e);
        }
    }

    private void handleMessage(KafkaMessage message, String key) {

        if (message.getEvent().equals(LIKE_EVENT)) {

            handleLikeEvent(message, key);
        } else if (message.getEvent().equals(REVOKE_LIKE_EVENT)) {

            handleRevokeLikeEvent(message, key);
        }
    }

    private void handleLikeEvent(KafkaMessage message, String key) {

        LikeRequestDto requestDto = mapperUtil.objFromJsonString(message.getMessage(), LikeRequestDto.class);
        boolean likeExists = likeRepository.existsByFromUserUuidIdAndToUserUuidId(requestDto.getFromUserUuid(), requestDto.getToUserUuid());

        if (likeExists) {
            return;
        }

        // Здесь выясняем есть ли лайк toUser -> fromUser
        // если есть, значит лайк взаимный
        UUID fromUser = requestDto.getToUserUuid();
        UUID toUser = requestDto.getFromUserUuid();
        Optional<Likes> optMutualLike = likeRepository.findLikeWithUsersExtracted(fromUser, toUser);

        if (optMutualLike.isPresent()) {

            Likes likes = optMutualLike.get();
            likes.setMutual(true);

            User user1 = likes.getFromUser();
            User user2 = likes.getToUser();

            User firstUser = user1.getId() < user2.getId() ? user1 : user2;
            User secondUser = user1.getId() < user2.getId() ? user2 : user1;

            MutualLikes mutualLikes = new MutualLikes()
                    .setFirstUser(firstUser)
                    .setSecondUser(secondUser)
                    .setFirstChecked(false)
                    .setSecondChecked(false)
                    .setMatchedAt(Instant.now());

            mutualLikesRepository.save(mutualLikes);
        }

        saveLikeInDb(requestDto, optMutualLike.isPresent());
        saveLikeInRedis(requestDto);

        log.info("Получено уведомление с ключом: {}", key);
        eventPublisher.publishEvent(new LikeProcessedEvent(requestDto));
    }

    private void handleRevokeLikeEvent(KafkaMessage message, String key) {

        LikeRequestDto requestDto = mapperUtil.objFromJsonString(message.getMessage(), LikeRequestDto.class);

        UUID fromUserUuid = requestDto.getFromUserUuid();
        UUID toUserUuid = requestDto.getToUserUuid();

        Optional<Likes> optLike = likeRepository.findLikeWithUsersExtracted(fromUserUuid, toUserUuid);
        if (optLike.isEmpty()) {

            // вообще то херня полная - такого быть не должно
            log.warn("Ошибка! Не могу найти Like {} -> {}", fromUserUuid, toUserUuid);
            return;
        }

        Likes like = optLike.get();

        // При взаимности в таблице 2 записи toUser -> fromUser AND fromUser -> toUser
        // fromUser это тот, кто инициирует запрос Like/RevokeLike
        // При отзыве лайка в записи toUser -> fromUser снимается флаг mutual,
        // а запись fromUser (инициатор отзыва лайка) -> toUser удаляется
        if (like.isMutual()) {

            likeRepository.setMutualFalse(toUserUuid, fromUserUuid);
        }
        handleDeleteLike(like);

        String cacheKey = USER_LIKES_SET + fromUserUuid;
        removeFromRedis(cacheKey, toUserUuid.toString());

        log.info("Получено уведомление с ключом: {}", key);
        eventPublisher.publishEvent(new LikeProcessedEvent(requestDto));
    }

    private void handleDeleteLike(Likes like) {

        if (like.isMutual()) {
            deleteMutualLike(like);
        }

        likeRepository.delete(like);
    }

    private void removeFromRedis(String cacheKey, String cacheValue) {

        boolean recoveryInProgress = recoveryRepository.getRecoveryStatus();
        if (recoveryInProgress) {

            saveLikesRecovery(RedisOpsFor.SET.getOpsForType(), RedisOperation.REMOVE.getOpType(), cacheKey, cacheValue);
            return;
        }

        try {

            redisTemplate.opsForSet().remove(cacheKey, cacheValue);
        } catch (Exception e) {

            setRecoveryFlagAndSave(RedisOpsFor.SET, RedisOperation.REMOVE, cacheKey, cacheValue);
        }
    }

    private void deleteMutualLike(Likes like) {

        User firstUser = like.getFromUser().getId() > like.getToUser().getId() ? like.getToUser() : like.getFromUser();
        User secondUser = like.getFromUser().getId() > like.getToUser().getId() ? like.getFromUser() : like.getToUser();
        mutualLikesRepository.deleteByFirstUserAndSecondUser(firstUser, secondUser);
    }

    private void saveLikeInDb(LikeRequestDto requestDto, boolean mutualLike) {

        User fromUser = userRepository.findByUuidId(requestDto.getFromUserUuid()).orElseThrow(UserNotFoundException::new);
        User toUser = userRepository.findByUuidId(requestDto.getToUserUuid()).orElseThrow(UserNotFoundException::new);

        Likes newLike = new Likes()
                .setCreatedAt(Instant.now())
                .setToUser(toUser)
                .setFromUser(fromUser)
                .setMutual(mutualLike)
                .setChecked(false);

        likeRepository.save(newLike);
    }

    private void saveLikeInRedis(LikeRequestDto requestDto) {

        String fromUserKey = USER_LIKES_SET + requestDto.getFromUserUuid();
        String cacheValue = requestDto.getToUserUuid().toString();

        boolean recoveryInProgress = recoveryRepository.getRecoveryStatus();
        if (recoveryInProgress) {

            saveLikesRecovery(RedisOpsFor.SET.getOpsForType(), RedisOperation.ADD.getOpType(), fromUserKey, cacheValue);
            return;
        }

        try {

            redisTemplate.opsForSet().add(fromUserKey, cacheValue);
            redisTemplate.expire(fromUserKey, likeTtl, TimeUnit.DAYS);
        } catch (Exception e) {

            setRecoveryFlagAndSave(RedisOpsFor.SET, RedisOperation.ADD, fromUserKey, cacheValue);
        }

    }

    private void saveLikesRecovery(String opsForType, String operation, String cacheKey, String cacheValue) {

        RedisTemplateRecovery recovery = new RedisTemplateRecovery()
                .setOpsFor(opsForType)
                .setOperation(operation)
                .setCacheKey(cacheKey)
                .setCacheValue(cacheValue);

        recoveryRepository.save(recovery);
    }

    private void setRecoveryFlagAndSave(RedisOpsFor opsFor, RedisOperation operation, String cacheKey, String cacheValue) {

        log.warn("Redis недоступен. Устанавливаю флаг восстановления в TRUE, пишу в таблицу RedisTemplateRecovery");
        recoveryRepository.setRecoveryStatusTrue();
        saveLikesRecovery(opsFor.getOpsForType(), operation.getOpType(), cacheKey, cacheValue);
    }
}
