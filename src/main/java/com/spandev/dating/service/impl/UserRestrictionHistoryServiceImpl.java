package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserRestrictionHistory;
import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.moderation.RestrictionType;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.security.PasswordNotCorrectException;
import com.spandev.dating.exception.user.DuplicateSelfDeleteException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.repository.UserRestrictionHistoryRepository;
import com.spandev.dating.repository.UserSessionRepository;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.UserRestrictionHistoryService;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserRestrictionHistoryServiceImpl implements UserRestrictionHistoryService {

    private final UserRepository userRepository;

    private final UserCacheService userCacheService;

    private final PasswordEncoder passwordEncoder;

    private final ApplicationEventPublisher eventPublisher;

    private final UserRestrictionHistoryRepository restrictionRepository;

    private final UserSessionRepository sessionRepository;

    @Override
    @Transactional
    public ServerResponse<Void> selfDelete(User currentUser, String password) {

        User user = userRepository.findByUuidWithDeletedBy(currentUser.getUuidId()).orElseThrow(UserNotFoundException::new);
        checkDeletionPossibility(user);

        boolean passwordCorrect = passwordEncoder.matches(password, user.getPasswordHash());
        if (!passwordCorrect) {

            log.warn("Attempt to delete account. Incorrect password. User UUID: {}", currentUser.getUuidId());
            throw new PasswordNotCorrectException();
        }

        Instant deletedAt = Instant.now();
        UserRestrictionHistory restriction = buildRestrictionEntity(user, deletedAt);
        restrictionRepository.save(restriction);
        sessionRepository.deleteAllByUser(user.getUuidId());
        user
                .setDeletedAt(deletedAt)
                .setDeletionReason(DeletionReason.USER_REQUEST)
                .setDeletedBy(user);

        eventPublisher.publishEvent(new UserEvents.UserDeletedEvent(user.getId()));
        userCacheService.evictProfileCache(user.getUuidId());

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    private void checkDeletionPossibility(User user) {

        Optional<UserRestrictionHistory> restriction =
                restrictionRepository.findActiveByUserIdAndRestrictionType(user.getId(), RestrictionType.SELF_DELETE);
        if (restriction.isPresent()) {

            log.warn("Duplicate self delete attempt. User UUID: {}", user.getUuidId());
            throw new DuplicateSelfDeleteException(String.valueOf(user.getUuidId()));
        }
    }

    private UserRestrictionHistory buildRestrictionEntity(User user, Instant deletedAt) {

        return new UserRestrictionHistory()
                .setUser(user)
                .setRestrictionType(RestrictionType.SELF_DELETE)
                .setReason(DeletionReason.USER_REQUEST)
                .setStartedAt(deletedAt)
                .setRestrictedBy(user);
    }
}
