package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.UserRestrictionService;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.UserRestrictionDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserRestrictionHistory;
import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.NotificationType;
import com.spandev.dating.enums.moderation.Operation;
import com.spandev.dating.enums.moderation.RestrictionType;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.events.UserNotificationEvent;
import com.spandev.dating.events.UserRestrictionEvent;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.repository.UserRestrictionHistoryRepository;
import com.spandev.dating.service.iface.NotificationService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserRestrictionServiceImpl implements UserRestrictionService {

    private final UserRestrictionHistoryRepository restrictionRepository;

    private final UserRepository userRepository;

    private final UserCacheService userCacheService;

    private final NotificationService notificationService;

    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public ServerResponse<Void> handleRestrictUser(UserRestrictionDto restrictionDto, User currentUser) {

        Status status;
        if (Operation.BLOCK.equals(restrictionDto.getOperation())) {

            log.debug("About to block user: {}, staff: {}", restrictionDto.getUserUuid(), currentUser.getUuidId());
            status = blockUser(restrictionDto, currentUser);
        } else if (Operation.UNBLOCK.equals(restrictionDto.getOperation())) {

            log.debug("About to unblock user: {}, staff: {}", restrictionDto.getUserUuid(), currentUser.getUuidId());
            status = unblockUser(restrictionDto.getUserUuid(), currentUser);
        } else {

            log.warn("Unknown operation: {}", restrictionDto.getOperation().toString());
            throw new IllegalArgumentException();
        }

        return new ServerResponse<Void>().setStatus(status);
    }

    private Status blockUser(UserRestrictionDto restrictionDto, User staffUser) {

        if (restrictionDto.getRestrictionType() == null || restrictionDto.getReason() == null) {

            log.error("Restriction type and deletion reason must be not null");
            throw new IllegalArgumentException("Restriction type and deletion reason must be not null");
        }

        Status status;

        UUID guiltyUserUuid = restrictionDto.getUserUuid();
        List<UserRestrictionHistory> restrictionList = restrictionRepository.findAllActiveByUserUuid(guiltyUserUuid);

        // Ищем SELF_DELETE
        Optional<UserRestrictionHistory> optionalSelfDelete = restrictionList.stream().filter(
                e -> RestrictionType.SELF_DELETE.equals(e.getRestrictionType())
        ).findFirst();

        // Ищем бан
        Optional<UserRestrictionHistory> optionalBan = restrictionList.stream().filter(
                e -> !RestrictionType.SELF_DELETE.equals(e.getRestrictionType())
        ).findFirst();

        log.debug("""
                
                {} restrictions found,
                ban: {},
                selfDelete: {}
                """, restrictionList.size(), optionalBan.isPresent(), optionalSelfDelete.isPresent()
        );

        if (optionalBan.isPresent()) {

            log.debug("Setting status {}", Status.USER_ALREADY_BLOCKED.getCode());
            status = Status.USER_ALREADY_BLOCKED;
        } else {

            User user;
            UserRestrictionHistory restriction;

            if (optionalSelfDelete.isPresent()) {

                // Если есть SELF_DELETE
                restriction = optionalSelfDelete.get();
                user = restriction.getUser();
            } else {

                // Если вообще нет restriction
                user = userRepository.findByUuidId(guiltyUserUuid).orElseThrow(UserNotFoundException::new);
            }

            RestrictionType restrictionType = restrictionDto.getRestrictionType();
            DeletionReason reason = restrictionDto.getReason();
            Instant restrictedUntil = restrictionType.getDays() != -1 ? // -1 - вечный бан
                    Instant.now().plus(restrictionType.getDays(), ChronoUnit.DAYS) :
                    null;
            Instant now = Instant.now();

            UserRestrictionHistory restricted = new UserRestrictionHistory()
                    .setUser(user)
                    .setRestrictionType(restrictionType)
                    .setReason(reason)
                    .setRestrictedUntil(restrictedUntil)
                    .setStartedAt(now)
                    .setRestrictedBy(staffUser);

            restrictionRepository.save(restricted);
            user
                    .setDeletionReason(reason)
                    .setDeletedAt(now)
                    .setDeletedBy(staffUser);

            status = Status.SUCCESS;

            log.debug("Clear user cache. Delete user from ES. User uuid: {}", user.getUuidId());
            userCacheService.evictProfileCache(user.getUuidId());
            userCacheService.evictNotificationsCntCache(user.getUuidId());
            eventPublisher.publishEvent(new UserEvents.UserDeletedEvent(user.getId()));
            handleBlockNotification(user, restrictionDto);
        }

        return status;
    }

    private void handleBlockNotification(User recipient, UserRestrictionDto restrictionDto) {

        saveNotification(recipient, restrictionDto);

        UserRestrictionEvent restrictionEvent = new UserRestrictionEvent()
                .setUserUuid(recipient.getUuidId())
                .setOperation(Operation.BLOCK);
        eventPublisher.publishEvent(restrictionEvent);

        UserNotificationEvent event = new UserNotificationEvent().setRecipientUuid(recipient.getUuidId());
        eventPublisher.publishEvent(event);
    }

    private void saveNotification(User recipient, UserRestrictionDto restrictionDto) {

        NotificationType type =
                switch (restrictionDto.getRestrictionType()) {

                    case BAN -> NotificationType.PROFILE_BLOCKED_BAN;
                    case FREEZE_3 -> NotificationType.PROFILE_BLOCKED_3;
                    case FREEZE_7 -> NotificationType.PROFILE_BLOCKED_7;
                    case FREEZE_21 -> NotificationType.PROFILE_BLOCKED_21;
                    default -> null;
                };

        notificationService.saveNewNotification(
                recipient,
                type,
                restrictionDto.getReason().getId(),
                null,
                restrictionDto.getStaffComment()
        );
    }

    private Status unblockUser(UUID userUuid, User staffUser) {

        Status status;
        List<UserRestrictionHistory> restrictionList = restrictionRepository.findAllActiveByUserUuid(userUuid);

        // Ищем SELF_DELETE
        Optional<UserRestrictionHistory> optionalSelfDelete = restrictionList.stream().filter(
                e -> RestrictionType.SELF_DELETE.equals(e.getRestrictionType())
        ).findFirst();

        // Ищем бан
        Optional<UserRestrictionHistory> optionalBan = restrictionList.stream().filter(
                e -> !RestrictionType.SELF_DELETE.equals(e.getRestrictionType())
        ).findFirst();

        log.debug("""
                
                {} Restrictions found,
                ban: {},
                selfDelete: {}
                """, restrictionList.size(), optionalBan.isPresent(), optionalSelfDelete.isPresent()
        );

        // Если есть удаление по собственной инициативе
        if (optionalSelfDelete.isPresent()) {

            UserRestrictionHistory selfDelete = optionalSelfDelete.get();
            User user = selfDelete.getUser();

            if (optionalBan.isEmpty()) {

                status = Status.SELF_DELETED;
            } else {

                UserRestrictionHistory restriction = optionalBan.get();

                // Если есть бан, то бан аннулируется, данные о SELF_DELETE дублируются в users
                Instant now = Instant.now();
                restriction
                        .setUndoneAt(now)
                        .setUndoneBy(staffUser)
                        .setEndedAt(now);

                user
                        .setDeletedAt(selfDelete.getStartedAt())
                        .setDeletedBy(user)
                        .setDeletionReason(DeletionReason.USER_REQUEST);

                status = Status.BAN_DEACTIVATED_USER_SELF_DELETED;
            }
        } else if (optionalBan.isPresent()) {

            UserRestrictionHistory restriction = optionalBan.get();
            User user = restriction.getUser();

            // Если есть только бан, то бан аннулируется, пользователь реабилитирован
            Instant now = Instant.now();
            restriction
                    .setUndoneAt(now)
                    .setUndoneBy(staffUser)
                    .setEndedAt(now);

            user
                    .setDeletedAt(null)
                    .setDeletedBy(null)
                    .setDeletionReason(null);

            status = Status.USER_ACTIVATED;

            log.debug("Clear user cache. Restore user in ES. User uuid: {}", user.getUuidId());
            userCacheService.evictProfileCache(user.getUuidId());
            eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));

            UserRestrictionEvent event = new UserRestrictionEvent()
                    .setUserUuid(user.getUuidId())
                    .setOperation(Operation.UNBLOCK);
            eventPublisher.publishEvent(event);
        } else {

            status = Status.USER_ACTIVE;
        }

        return status;
    }
}
