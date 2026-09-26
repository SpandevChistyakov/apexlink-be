package com.spandev.dating.securityservice.impl;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.ChangePassDto;
import com.spandev.dating.entity.ChangePasswordRequest;
import com.spandev.dating.entity.User;
import com.spandev.dating.events.NewEmailEvent;
import com.spandev.dating.exception.security.ChangePasswordRequestCompleteException;
import com.spandev.dating.exception.security.ChangePasswordTokenNotFoundException;
import com.spandev.dating.exception.security.InvalidTokenException;
import com.spandev.dating.exception.security.PasswordNotCorrectException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.ChangePasswordRequestRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.securityservice.iface.ChangePasswordService;
import com.spandev.dating.securityservice.util.SecurityServiceUtil;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.UserSessionService;
import com.spandev.dating.service.util.DataEncryptionService;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.validator.iface.DataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.CHANGE_PASSWORD_REQUEST;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChangePasswordServiceImpl implements ChangePasswordService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final DataValidator dataValidator;

    private final DataEncryptionService encryptionService;

    private final UserSessionService sessionService;

    private final UserCacheService cacheService;

    private final ChangePasswordRequestRepository passwordRequestRepository;

    private final SecurityServiceUtil securityServiceUtil;

    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.security.jwt.secret}")
    private String secretKey;

    @Override
    @Transactional
    public void handleChangePasswordRequest(User currentUser, ChangePassDto changePassDto) {

        User user = userRepository.findByUuidId(currentUser.getUuidId())
                .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с UUID " + currentUser.getUuidId()));

        checkPasswords(currentUser, changePassDto);
        ChangePasswordRequest passwordRequest = buildRequest(user, changePassDto.getNewPassword());
        securityServiceUtil.completeActiveRequest(user);
        passwordRequest = passwordRequestRepository.save(passwordRequest);
        prepareEmailAndPublishEvent(user, passwordRequest);
    }

    private void checkPasswords(User currentUser, ChangePassDto changePassDto) {

        if (!passwordEncoder.matches(changePassDto.getCurrentPassword(), currentUser.getPasswordHash())) {

            throw new PasswordNotCorrectException("Неверный пароль");
        }

        dataValidator.validatePass(changePassDto.getNewPassword());
    }

    private ChangePasswordRequest buildRequest(User user, String newPass) {

        String passHash = passwordEncoder.encode(newPass);
        return new ChangePasswordRequest()
                .setUser(user)
                .setNewPassword(passHash)
                .setCreatedAt(Instant.now())
                .setCompleted(false);
    }

    private void prepareEmailAndPublishEvent(User user, ChangePasswordRequest passwordRequest) {

        String confirmToken = generateToken(user, passwordRequest.getId(), "confirm");
        String cancelToken = generateToken(user, passwordRequest.getId(), "cancel");
        String email = encryptionService.decrypt(user.getEmailEncrypted(), user.getEmailIv());

        eventPublisher.publishEvent(
                new NewEmailEvent()
                        .setEmail(email)
                        .setConfirmToken(confirmToken)
                        .setCancelToken(cancelToken)
                        .setType(CHANGE_PASSWORD_REQUEST)
        );
    }

    public String generateToken(User user, Long requestId, String type) {

        Algorithm algorithm = Algorithm.HMAC256(secretKey);

        Instant now = Instant.now();
        Instant expiresAt = now.plus(15, ChronoUnit.MINUTES);

        return JWT.create()
                .withSubject(type)
                .withClaim("requestId", requestId)
                .withClaim("userUuid", String.valueOf(user.getUuidId()))
                .withIssuer("apexlink.ru")
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(expiresAt))
                .sign(algorithm);
    }

    @Override
    @Transactional
    public ServerResponse<Void> handleChangePassword(ChangePassDto changePassDto) {

        String token = changePassDto.getToken();
        if (token == null) {

            throw new ChangePasswordTokenNotFoundException("Токен отсутствует");
        }

        DecodedJWT decodedJWT;
        try {

            decodedJWT = JWT.require(Algorithm.HMAC256(secretKey))
                    .withIssuer("apexlink.ru")
                    .build()
                    .verify(token);
        } catch (TokenExpiredException e) {

            log.warn("Token expired");
            return new ServerResponse<Void>().setStatus(Status.PASSWORD_CHANGE_TOKEN_EXPIRED);
        }


        Long requestId = decodedJWT.getClaim("requestId").asLong();
        String userUuid = decodedJWT.getClaim("userUuid").asString();
        String subject = decodedJWT.getSubject();

        User user = userRepository.findByUuidId(UUID.fromString(userUuid))
                .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с UUID " + userUuid));
        ChangePasswordRequest changePasswordRequest = passwordRequestRepository.findByIdAndCompletedFalseAndUserUuidId(requestId, user.getUuidId());

        validateData(changePasswordRequest, subject);

        Status status;
        changePasswordRequest
                .setCompleted(true)
                .setSuccess(true);
        if (subject.equals("confirm")) {

            changePasswordRequest
                    .setConfirmed(Instant.now());
            user
                    .setPasswordHash(changePasswordRequest.getNewPassword());
            cacheService.evictProfileCache(user.getUuidId());
            sessionService.deleteAllByUser(user);
            status = Status.PASSWORD_CHANGED;
        } else {

            changePasswordRequest
                    .setCanceled(Instant.now());
            status = Status.PASSWORD_CHANGE_CANCELED;
        }

        return new ServerResponse<Void>().setStatus(status);
    }

    private void validateData(ChangePasswordRequest changePasswordRequest, String subject) {

        if (changePasswordRequest == null) {

            throw new ChangePasswordRequestCompleteException();
        }

        if (!subject.equals("confirm") && !subject.equals("cancel")) {

            throw new InvalidTokenException("Неизвестный тип токена");
        }
    }

}
