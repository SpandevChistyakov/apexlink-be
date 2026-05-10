package com.spandev.dating.service.util;

import com.spandev.dating.dto.moderation.FieldModerationStatsDto;
import com.spandev.dating.entity.Moderation;
import com.spandev.dating.enums.moderation.AiModerationVerdict;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.ModerationRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.spandev.dating.constant.RedisKey.FIELDS_MODERATION_STATS;

@Slf4j
@Service
@RequiredArgsConstructor
public class FieldModerationStatsUtil {

    private final RecoveryStatusCache recoveryStatusCache;

    private final ModerationRepository moderationRepository;

    private final MapperUtil mapperUtil;

    private final CacheUtil cacheUtil;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RedisTemplate<String, String> redisTemplate;

    @Transactional(readOnly = true)
    public FieldModerationStatsDto getStats(UUID uuid) {

        String cacheKey = FIELDS_MODERATION_STATS + uuid;

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            log.debug("Recovery in progress. Fetching FieldModerationStats data from DB");
            return getModerationStatsFromDB(uuid);
        } else {

            try {

                String rawStats = redisTemplate.opsForValue().get(cacheKey);
                if (rawStats != null) {

                    return mapperUtil.objFromJsonString(rawStats, FieldModerationStatsDto.class);
                }

                log.debug("FieldModerationStats not found in redis for userUuid {}", uuid);
                FieldModerationStatsDto dto = getModerationStatsFromDB(uuid);
                cacheUtil.saveFieldsModerationStatsToRedis(uuid, dto);

                return dto;
            } catch (Exception e) {

                log.debug("Redis unavailable. Fetching FieldModerationStats from DB");
                recoveryRepository.setRecoveryStatus(true);
                return getModerationStatsFromDB(uuid);
            }
        }
    }

    private FieldModerationStatsDto getModerationStatsFromDB(UUID uuid) {

        List<Moderation> userFields = moderationRepository.findAllByUserUuidId(uuid);

        Map<String, FieldModerationStatsDto.FieldModerationData> fieldMap = new HashMap<>();
        for (Moderation moderation : userFields) {

            boolean appealAllowed =
                    moderation.getAiVerdict().equals(AiModerationVerdict.REJECTED) &&
                            moderation.getAppealStatus() == null &&
                            moderation.getHumanVerdict() == null;
            fieldMap.put(
                    moderation.getFieldName().getCamelName(),
                    new FieldModerationStatsDto.FieldModerationData()
                            .setFinalStatus(moderation.getFinalStatus())
                            .setAppealStatus(moderation.getAppealStatus())
                            .setAppealAllowed(appealAllowed)
            );
        }

        return new FieldModerationStatsDto().setModerationStatsMap(fieldMap);
    }
}
