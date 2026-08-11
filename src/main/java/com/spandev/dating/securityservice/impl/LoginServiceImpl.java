package com.spandev.dating.securityservice.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.dto.security.CredentialsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserRestrictionHistory;
import com.spandev.dating.entity.UserSession;
import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.moderation.RestrictionType;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.exception.security.BadCredentialsException;
import com.spandev.dating.repository.UserRestrictionHistoryRepository;
import com.spandev.dating.repository.UserSessionRepository;
import com.spandev.dating.securityservice.iface.LoginService;
import com.spandev.dating.securityservice.iface.SecurityUtilService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.UserSessionService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.validator.iface.DataValidator;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.spandev.dating.constant.Constants.LOGIN_ACTION;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoginServiceImpl implements LoginService {

    private final PasswordEncoder encoder;

    private final SecurityUtilService utilService;

    private final DataValidator dataValidator;

    private final UserSessionService sessionService;

    private final UserCacheService userCacheService;

    private final UserSessionRepository sessionRepository;

    private final UserRestrictionHistoryRepository restrictionRepository;

    private final HmacUtil hmacUtil;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    @Transactional
    public ServerResponse<AuthResponse> login(CredentialsDto credentialsDto, HttpServletRequest httpRequest) {

        dataValid(credentialsDto);
        User user = utilService.fetchUser(credentialsDto.getEmail());

        UserSession session = createSession(user);
        AuthResponse authResponse = utilService.buildTokenDto(session, LOGIN_ACTION);

        passwordValid(credentialsDto.getPass(), user);
        sessionService.updateSession(session, authResponse, httpRequest);
        session.setUser(user);
        checkRestriction(user, authResponse);

        return new ServerResponse<AuthResponse>().setPayload(authResponse).setStatus(Status.SUCCESS);
    }

    private void checkRestriction(User user, AuthResponse authResponse) {

        List<UserRestrictionHistory> restrictionList = restrictionRepository.findAllActiveByUserId(user.getId());


        if (restrictionList.isEmpty()) {

            if (user.getDeletionReason() != null && DeletionReason.NO_ACTIVITY.equals(user.getDeletionReason())) {

                // если пользователь долгое время (app.user.days-before-deactivate) был неактивен,
                // то у него установлен DeletionReason.NO_ACTIVITY
                // в RestrictionHistory это не отображается
                // при логине восстанавливаем
                user
                        .setDeletedBy(null)
                        .setDeletionReason(null)
                        .setDeletedAt(null);

                authResponse
                        .setProfileBlocked(false);

                applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
                userCacheService.evictProfileCache(user.getUuidId());
            }
        }
        // если есть записи об ограничениях пользователя
        else {

            // активный бан
            Optional<UserRestrictionHistory> optBan = restrictionList.stream()
                    .filter(e -> !RestrictionType.SELF_DELETE.equals(e.getRestrictionType())).findFirst();
            // активный SELF_DELETE
            Optional<UserRestrictionHistory> optSelfDelete = restrictionList.stream()
                    .filter(e -> RestrictionType.SELF_DELETE.equals(e.getRestrictionType())).findFirst();

            // если есть активный бан
            optBan.ifPresent(restriction -> {
                authResponse.setProfileBlocked(true);
                if (restriction.getRestrictedUntil() != null) {
                    authResponse.setRestrictedUntil(restriction.getRestrictedUntil().getEpochSecond());
                }
            });

            // если есть SELF_DELETE
            if (optSelfDelete.isPresent()) {

                Instant now = Instant.now();
                UserRestrictionHistory selfDelete = optSelfDelete.get();
                selfDelete
                        .setEndedAt(now)
                        .setUndoneBy(user)
                        .setUndoneAt(now);

                // если только SELF_DELETE
                if (restrictionList.size() == 1) {

                    user
                            .setDeletedBy(null)
                            .setDeletionReason(null)
                            .setDeletedAt(null);
                    applicationEventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
                }
            }
        }
    }

    private UserSession createSession(User user) {

        UserSession session = new UserSession()
                .setUser(user)
                .setRefreshTokenHash("dummy")
                .setExpiresAt(Instant.now())
                .setCreatedAt(Instant.now())
                .setTokenLastUsedAt(Instant.now())
                .setUserAgent("dummy")
                .setIpAddress("dummy")
                .setDeviceType("dummy")
                .setOs("dummy")
                .setBrowser("dummy")
                .setBrowserVersion("dummy")
                .setDeviceFingerprint("dummy")
                .setCountryCode("na")
                .setCity("dummy");

        return sessionRepository.save(session);
    }

    @Override
    @Transactional
    public void deleteRefreshToken(User currentUser, String refreshToken) {

        String tokenHashed = hmacUtil.hmacForRefreshToken(refreshToken);
        Optional<UserSession> optSession = sessionRepository.findByRefreshTokenHash(tokenHashed);

        if (optSession.isEmpty()) return;

        UserSession session = optSession.get();
        if (Objects.equals(session.getUser().getId(), currentUser.getId())) {

            sessionRepository.deleteByRefreshToken(tokenHashed);
        }
    }

    private void dataValid(CredentialsDto credentialsDto) {

        if (!dataValidator.validateEmail(credentialsDto.getEmail())) {

            log.warn("Невалидный E-mail: {}", credentialsDto.getEmail());
            throw new BadCredentialsException();
        }

        dataValidator.validatePass(credentialsDto.getPass());
    }

    private void passwordValid(String pass, User user) {

        if (!encoder.matches(pass, user.getPasswordHash())) {

            throw new BadCredentialsException();
        }
    }

}
