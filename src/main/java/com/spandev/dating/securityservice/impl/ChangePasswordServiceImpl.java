package com.spandev.dating.securityservice.impl;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.ChangePassDto;
import com.spandev.dating.entity.ChangePasswordRequest;
import com.spandev.dating.entity.User;
import com.spandev.dating.exception.security.*;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.ChangePasswordRequestRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.securityservice.iface.ChangePasswordService;
import com.spandev.dating.service.iface.EmailService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.UserSessionService;
import com.spandev.dating.service.util.DataEncryptionService;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.validator.iface.DataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChangePasswordServiceImpl implements ChangePasswordService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final DataValidator dataValidator;

    private final EmailService emailService;

    private final DataEncryptionService encryptionService;

    private final UserSessionService sessionService;

    private final UserCacheService cacheService;

    private final ChangePasswordRequestRepository passwordRequestRepository;

    @Value("${app.security.jwt.secret}")
    private String secretKey;

    @Override
    @Transactional
    public ServerResponse<Void> handleChangePasswordRequest(User currentUser, ChangePassDto changePassDto) {

        User user = userRepository.findByUuidId(currentUser.getUuidId())
                .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с UUID " + currentUser.getUuidId()));

        checkPasswords(currentUser, changePassDto);
        ChangePasswordRequest passwordRequest = buildRequest(user, changePassDto.getNewPassword());
        completeActiveRequest(user);
        passwordRequest = passwordRequestRepository.save(passwordRequest);
        prepareAndSendEmail(user, passwordRequest);

        return new ServerResponse<Void>().setStatus(Status.CHANGE_PASSWORD_REQUEST_CREATED);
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

    private void completeActiveRequest(User user) {

        ChangePasswordRequest activeRequest = passwordRequestRepository.findByCompletedFalseAndUserUuidId(user.getUuidId());
        if (activeRequest != null) {

            activeRequest
                    .setCompleted(true)
                    .setSuccess(false);
        }
    }

    private void prepareAndSendEmail(User user, ChangePasswordRequest passwordRequest) {

        String confirmToken = generateToken(user, passwordRequest.getId(), "confirm");
        String cancelToken = generateToken(user, passwordRequest.getId(), "cancel");
        String email = encryptionService.decrypt(user.getEmailEncrypted(), user.getEmailIv());

        emailService.sendChangePasswordInstruction(email, confirmToken, cancelToken);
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

            throw new ChangePasswordTokenExpiredException();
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

        Instant expiresAt = changePasswordRequest.getCreatedAt().plus(15, ChronoUnit.MINUTES);
        if (expiresAt.isBefore(Instant.now())) {

            log.info("Срок действия токена истёк");
            throw new ChangePasswordTokenExpiredException();
        }
    }

}
