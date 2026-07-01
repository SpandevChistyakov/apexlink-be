package com.spandev.dating.service.impl;

import com.spandev.dating.dto.BlackLIstDto;
import com.spandev.dating.dto.VideoAnswerDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.service.iface.BlackListService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.UserVideoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserVideoServiceImpl implements UserVideoService {

    private final UserCacheService userCacheService;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RecoveryStatusCache recoveryStatusCache;

    private final BlackListService blackListService;

    @Override
    public List<VideoAnswerDto> getUserVideo(User currentUser, UUID userUuid) {

        List<VideoAnswerDto> resList;
        if (heBlockedMe(currentUser, userUuid)) {

            return Collections.emptyList();
        }

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            log.warn("Флаг восстановления активен. Использую базу для генерации ссылок на видео");
            resList = userCacheService.generateUserVideoUrls(userUuid);
        } else {

            try {

                resList = userCacheService.getUserVideoUrlsFromCache(userUuid);
            } catch (Exception e) {

                log.warn("Redis недоступен. Устанавливаю флаг восстановления в TRUE");
                recoveryRepository.setRecoveryStatus(true);

                log.warn("Redis недоступен. Использую базу для генерации ссылок на видео");
                resList = userCacheService.generateUserVideoUrls(userUuid);
            }
        }

        boolean notOwner = !currentUser.getUuidId().equals(userUuid); // не владелец видео
        boolean notStaffUser = currentUser.getAccessType().isAppUser(); // не сотрудник

        if (notStaffUser) {
            resList = resList.stream()
                    .peek(e -> e.setVideoHash(null))
                    .filter(e -> !notOwner || FinalModerationStatus.APPROVED.equals(e.getFinalStatus()))
                    .peek(e -> {
                        if (notOwner) {
                            e.setFinalStatus(null);
                        }
                    })
                    .toList();
        }

        return resList;
    }

    private boolean heBlockedMe(User currentUser, UUID userUuid) {

        BlackLIstDto bl = blackListService.isInBlackList(currentUser, userUuid);
        return bl.isHeBlockedMe();
    }
}