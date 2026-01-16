package com.spandev.dating.securityservice.impl;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.ChangePassDto;
import com.spandev.dating.dto.security.RestorePassDto;
import com.spandev.dating.entity.RestorePass;
import com.spandev.dating.entity.User;
import com.spandev.dating.exception.email.InvalidEmailException;
import com.spandev.dating.exception.security.ChangePasswordRequestCompleteException;
import com.spandev.dating.exception.security.ChangePasswordRequestTokenAlreadyUsedException;
import com.spandev.dating.exception.security.ChangePasswordTokenExpiredException;
import com.spandev.dating.exception.security.ChangePasswordTokenNotFoundException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.RestorePassRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.repository.UserSessionRepository;
import com.spandev.dating.securityservice.iface.PasswordService;
import com.spandev.dating.service.iface.EmailService;
import com.spandev.dating.service.util.EmailHmacUtil;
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

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordServiceImpl implements PasswordService {

    private final UserRepository userRepository;

    private final RestorePassRepository restorePassRepository;

    private final PasswordEncoder encoder;

    private final EmailService emailService;

    private final DataValidator dataValidator;

    private final EmailHmacUtil emailHmacUtil;

    private final UserSessionRepository sessionRepository;

    @Value("${security.jwt.token.secret-key:secret-key}")
    private String secretKey;

    @Override
    @Transactional
    public ServerResponse<Void> handleRestorePassQuery(RestorePassDto restorePassDto) {

        if (!dataValidator.validateEmail(restorePassDto.getEmail())) {

            throw new InvalidEmailException();
        }

        // Всегда возвращаем OK, даже если email не найден
        String emailHash = emailHmacUtil.hmac(restorePassDto.getEmail());
        userRepository.findByEmailHash(emailHash).ifPresent(user -> {

            RestorePass activeRequest = restorePassRepository.findByConfirmedFalseAndCanceledFalseAndUser(user);
            if (activeRequest != null) {

                activeRequest.setCanceled(true);
            }

            RestorePass restorePass = new RestorePass()
                    .setUser(user)
                    .setConfirmed(false)
                    .setCanceled(false)
                    .setExpiresAt(Instant.now().plus(15, ChronoUnit.MINUTES));

            restorePass = restorePassRepository.save(restorePass);
            String token = generateToken(user, restorePass.getId());
            sendRestoreEmail(restorePassDto.getEmail(), token);

            log.info("Токен восстановления отправлен для email: {}", restorePassDto.getEmail());
        });

        return new ServerResponse<Void>().setStatus(Status.PASSWORD_CHANGE_REQUEST_CREATED);
    }

    private void sendRestoreEmail(String email, String token) {

        emailService.sendRestorePasswordEmail(email, token);
    }

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<Void> validateRestorePasswordToken(String token) {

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

        RestorePass restorePass = restorePassRepository.findByIdAndUser(requestId, UUID.fromString(userUuid));

        if (restorePass == null) {

            throw new ChangePasswordTokenNotFoundException();
        }

        if (restorePass.getCanceled() || restorePass.getConfirmed()) {

            throw new ChangePasswordRequestTokenAlreadyUsedException();
        }

        return new ServerResponse<Void>().setStatus(Status.CHANGE_PASSWORD_TOKEN_VALID);
    }

    @Override
    @Transactional
    public ServerResponse<Void> changePassword(ChangePassDto changePassDto) {

        DecodedJWT decodedJWT;
        try {

            decodedJWT = JWT.require(Algorithm.HMAC256(secretKey))
                    .withIssuer("apexlink.ru")
                    .build()
                    .verify(changePassDto.getToken());
        } catch (TokenExpiredException e) {

            throw new ChangePasswordTokenExpiredException();
        }

        Long requestId = decodedJWT.getClaim("requestId").asLong();
        String userUuid = decodedJWT.getClaim("userUuid").asString();

        User user = userRepository.findByUuidId(UUID.fromString(userUuid)).orElseThrow(UserNotFoundException::new);
        RestorePass restorePass = restorePassRepository.findByIdAndUser(requestId, UUID.fromString(userUuid));

        if (restorePass == null) {

            throw new ChangePasswordRequestTokenAlreadyUsedException();
        }

        if (restorePass.getCanceled() || restorePass.getConfirmed()) {

            throw new ChangePasswordRequestCompleteException();
        }

        user.setPasswordHash(encoder.encode(changePassDto.getNewPassword()));
        userRepository.save(user);

        restorePass.setConfirmed(true);
        sessionRepository.deleteAllByUser(user.getUuidId());

        log.info("Пароль изменен для пользователя: {}", user.getUuidId());
        return new ServerResponse<Void>().setStatus(Status.PASSWORD_CHANGED);
    }

    public String generateToken(User user, Long requestId) {

        Algorithm algorithm = Algorithm.HMAC256(secretKey);

        Instant now = Instant.now();
        Instant expiresAt = now.plus(15, ChronoUnit.MINUTES);

        return JWT.create()
                .withClaim("requestId", requestId)
                .withClaim("userUuid", String.valueOf(user.getUuidId()))
                .withIssuer("apexlink.ru")
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(expiresAt))
                .sign(algorithm);
    }
}