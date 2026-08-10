package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.ComplaintProcessService;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.ChangeFieldStatusDto;
import com.spandev.dating.entity.Moderation;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.NotificationType;
import com.spandev.dating.enums.UserField;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.enums.moderation.HumanModerationVerdict;
import com.spandev.dating.enums.moderation.Operation;
import com.spandev.dating.events.UserNotificationEvent;
import com.spandev.dating.exception.moderation.ModerationNotFoundException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.ModerationRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.NotificationService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static com.spandev.dating.constant.RedisKey.FIELDS_MODERATION_STATS;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintProcessServiceImpl implements ComplaintProcessService {

    private final ModerationRepository moderationRepository;

    private final HmacUtil hmacUtil;

    private final UserCacheService userCacheService;

    private final UserRepository userRepository;

    private final NotificationService notificationService;

    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public ServerResponse<Void> changeFieldStatus(User currentUser, ChangeFieldStatusDto changeFieldStatusDto) {

        if (changeFieldStatusDto.getField() == null ||
                changeFieldStatusDto.getOperation() == null ||
                changeFieldStatusDto.getText() == null) {

            log.error("All fields required");
            throw new IllegalArgumentException();
        }

        Moderation moderation = moderationRepository.findByUserUuidIdAndFieldName(
                changeFieldStatusDto.getUserUuid(),
                changeFieldStatusDto.getField()
        ).orElseThrow(ModerationNotFoundException::new);

        String textHash = hmacUtil.sha256(changeFieldStatusDto.getText());
        if (!moderation.getContentHash().equals(textHash)) {

            log.warn("Text changed for moderation {}: expected {}, actual {}",
                    moderation.getId(), moderation.getContentHash(), textHash);
            return new ServerResponse<Void>().setStatus(Status.TEXT_CHANGED);
        }

        FinalModerationStatus finalStatus =
                changeFieldStatusDto.getOperation().equals(Operation.BLOCK) ?
                        FinalModerationStatus.REJECTED : FinalModerationStatus.APPROVED;

        HumanModerationVerdict verdict =
                changeFieldStatusDto.getOperation().equals(Operation.BLOCK) ?
                        HumanModerationVerdict.REJECTED : HumanModerationVerdict.APPROVED;

        moderation
                .setHumanModerator(currentUser)
                .setHumanVerdict(verdict)
                .setHumanCheckedAt(Instant.now())
                .setFinalStatus(finalStatus);

        String key = FIELDS_MODERATION_STATS + changeFieldStatusDto.getUserUuid();
        userCacheService.deleteByKeyFromRedisTemplate(key);
        userCacheService.evictProfileCache(changeFieldStatusDto.getUserUuid());
        userCacheService.evictNotificationsCntCache(changeFieldStatusDto.getUserUuid());

        saveNotification(finalStatus, changeFieldStatusDto);
        sendNotification(finalStatus, changeFieldStatusDto);

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    private void saveNotification(FinalModerationStatus finalStatus, ChangeFieldStatusDto dto) {

        if (FinalModerationStatus.REJECTED.equals(finalStatus)) {

            User user = userRepository.findByUuidId(dto.getUserUuid()).orElseThrow(UserNotFoundException::new);
            NotificationType type = UserField.ABOUT_ME.equals(dto.getField())
                    ? NotificationType.TEXT_ABOUT_ME_REJECTED
                    : NotificationType.TEXT_ABOUT_PARTNER_REJECTED;

            notificationService.saveNewNotification(
                    user,
                    type,
                    dto.getBlockReason().getId(),
                    dto.getText(),
                    dto.getStaffComment()
            );
        }
    }

    private void sendNotification(FinalModerationStatus finalStatus, ChangeFieldStatusDto changeFieldStatusDto) {

        if (FinalModerationStatus.REJECTED.equals(finalStatus)) {

            UUID userUuid = changeFieldStatusDto.getUserUuid();
            UserNotificationEvent event = new UserNotificationEvent().setRecipientUuid(userUuid);

            log.debug("About to send notification for user {}", userUuid);
            eventPublisher.publishEvent(event);
        }
    }
}
