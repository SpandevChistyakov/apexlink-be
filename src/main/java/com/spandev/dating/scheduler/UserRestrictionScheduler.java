package com.spandev.dating.scheduler;

import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserRestrictionHistory;
import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.moderation.Operation;
import com.spandev.dating.enums.moderation.RestrictionType;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.events.UserRestrictionEvent;
import com.spandev.dating.repository.UserRestrictionHistoryRepository;
import com.spandev.dating.service.iface.UserCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserRestrictionScheduler {

    private final UserRestrictionHistoryRepository restrictionRepository;

    private final UserCacheService userCacheService;

    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @Scheduled(cron = "${app.user-restriction-cron}")
    public void unblockUsersAfterBan() {

        log.debug("Запущен процесс разблокировки пользователей после временного бана");

        Instant now = Instant.now();
        List<RestrictionType> temporaryTypes = List.of(
                RestrictionType.FREEZE_3,
                RestrictionType.FREEZE_7,
                RestrictionType.FREEZE_21
        );
        List<UserRestrictionHistory> restrictionList = restrictionRepository.findAllBanedWithUsers(temporaryTypes);
        log.info("Всего найдено {} записей в таблице UserRestrictionHistory", restrictionList.size());

        List<UserRestrictionHistory> bansExpired = restrictionList.stream()
                .filter(r -> now.isAfter(r.getRestrictedUntil()))
                .toList();

        if (bansExpired.isEmpty()) {
            log.info("Нет пользователей с истекшим сроком бана");
            return;
        }

        for (UserRestrictionHistory restriction : bansExpired) {

            restriction.setEndedAt(now);

            User user = restriction.getUser();
            Optional<UserRestrictionHistory> optionalSelfDeleted =
                    restrictionRepository.findActiveByUserIdAndRestrictionType(user.getId(), RestrictionType.SELF_DELETE);
            if (optionalSelfDeleted.isPresent()) {

                UserRestrictionHistory selfDelete = optionalSelfDeleted.get();

                log.debug("""
                        
                        User self deleted.
                        Setting user fields:
                        deletedBy: user {},
                        deletionReason: {},
                        deletedAt: {}
                        """, user.getUuidId(), DeletionReason.USER_REQUEST.toString(), selfDelete.getStartedAt());

                user
                        .setDeletedBy(user)
                        .setDeletionReason(DeletionReason.USER_REQUEST)
                        .setDeletedAt(selfDelete.getStartedAt());
            } else {

                log.debug("Setting deletion fields to NULL, restore user in ES. User UUID: {}", user.getUuidId());
                user
                        .setDeletedBy(null)
                        .setDeletionReason(null)
                        .setDeletedAt(null);

                UserRestrictionEvent event = new UserRestrictionEvent()
                        .setUserUuid(user.getUuidId())
                        .setOperation(Operation.UNBLOCK);

                userCacheService.evictProfileCache(user.getUuidId());
                eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
                eventPublisher.publishEvent(event);
            }
        }
    }
}
