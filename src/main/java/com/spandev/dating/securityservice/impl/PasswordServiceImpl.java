package com.spandev.dating.securityservice.impl;

import com.spandev.dating.dto.security.ChangePassDto;
import com.spandev.dating.dto.security.RestorePassDto;
import com.spandev.dating.entity.RestorePass;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.RestorePassRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.securityservice.iface.PasswordService;
import com.spandev.dating.service.EmailCrypto;
import com.spandev.dating.service.iface.EmailService;
import com.spandev.dating.validator.iface.DataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordServiceImpl implements PasswordService {

    private final UserRepository userRepository;

    private final RestorePassRepository restorePassRepository;

    private final PasswordEncoder encoder;

    private final EmailService emailService;

    private final DataValidator dataValidator;

    private final EmailCrypto emailCrypto;

    @Value("${server.host}")
    private String host;

    @Override
    @Transactional
    public HttpStatus restorePass(RestorePassDto restorePassDto) {

        try {

            if (!dataValidator.validateEmail(restorePassDto.getEmail())) {
                return HttpStatus.BAD_REQUEST;
            }

            // Всегда возвращаем OK, даже если email не найден
            String emailHash = emailCrypto.hmac(restorePassDto.getEmail());
            userRepository.findByEmailHash(emailHash).ifPresent(user -> {
                String rawToken = generateSecureToken();

                byte[] iv = emailCrypto.generateIv();
                byte[] emailEncrypted = emailCrypto.encrypt(restorePassDto.getEmail(), iv);

                RestorePass restorePass = new RestorePass()
                        .setEmailIv(iv)
                        .setEmailEncrypted(emailEncrypted)
                        .setEmailHash(emailHash)
                        .setConfirmToken(encoder.encode(rawToken))
                        .setExpiresAt(Instant.now().plus(1, ChronoUnit.HOURS));

                restorePassRepository.save(restorePass);
                sendRestoreEmail(restorePassDto.getEmail(), rawToken);

                log.info("Токен восстановления отправлен для email: {}", restorePassDto.getEmail());
            });

            return HttpStatus.OK;

        } catch (DataAccessException e) {
            log.error("ОШИБКА! Не могу сохранить RestorePass, email: {}", restorePassDto.getEmail(), e);
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    private String generateSecureToken() {

        byte[] tokenBytes = new byte[32];
        new SecureRandom().nextBytes(tokenBytes);
        return HexFormat.of().formatHex(tokenBytes);
    }

    private void sendRestoreEmail(String email, String rawToken) {

        String resetLink = "https://" + host + "/new-password?token=" + rawToken;
        log.info("Ссылка для восстановления пароля для {}: {}", email, resetLink);
        emailService.sendRestorePasswordEmail(email, resetLink);
    }

    @Override
    @Transactional(readOnly = true)
    public HttpStatus validateResetPassToken(String rawToken) {

        if (tokenFormatNotValid(rawToken)) {

            return HttpStatus.BAD_REQUEST;
        }

        List<RestorePass> activeTokens = restorePassRepository.findAllByExpiresAtAfter(Instant.now());
        int matches = getMatchCnt(rawToken, activeTokens);

        return switch (matches) {
            case 1 -> HttpStatus.OK;
            case 0 -> HttpStatus.NOT_FOUND;
            default -> {
                log.warn("Найдено несколько совпадающих токенов: {}", matches);
                yield HttpStatus.CONFLICT;
            }
        };
    }

    @Override
    @Transactional
    public HttpStatus changePassword(ChangePassDto changePassDto) {

        if (tokenFormatNotValid(changePassDto.getToken())) {

            return HttpStatus.BAD_REQUEST;
        }

        List<RestorePass> activeTokens = restorePassRepository.findAllByExpiresAtAfter(Instant.now());

        // Находим конкретный токен
        RestorePass targetRestorePass = activeTokens.stream()
                .filter(t -> encoder.matches(changePassDto.getToken(), t.getConfirmToken()))
                .findFirst()
                .orElse(null);

        if (targetRestorePass == null) {
            return HttpStatus.NOT_FOUND;
        }

        // Проверяем, что нет дубликатов
        if (getMatchCnt(changePassDto.getToken(), activeTokens) > 1) {
            log.error("Обнаружено несколько активных токенов для смены пароля");
            return HttpStatus.CONFLICT;
        }

        // Обновляем пароль пользователя
        User user = userRepository.findByEmailHash(targetRestorePass.getEmailHash())
                .orElse(null);

        if (user == null) {
            return HttpStatus.NOT_FOUND;
        }

        user.setPass(encoder.encode(changePassDto.getNewPassword()));
        user.setRefreshToken(null);
        userRepository.save(user);

        // Удаляем все токены с указанным email
        restorePassRepository.deleteByEmail(targetRestorePass.getEmailHash());

        log.info("Пароль успешно изменен для пользователя: {}", targetRestorePass.getEmailHash());
        return HttpStatus.OK;
    }

    private int getMatchCnt(String rawToken, List<RestorePass> activeTokens) {

        int matches = 0;
        for (RestorePass restorePass : activeTokens) {
            if (encoder.matches(rawToken, restorePass.getConfirmToken())) {
                matches++;
            }
        }
        return matches;
    }

    public boolean tokenFormatNotValid(String token) {
        // Проверка длины
        if (token.length() != 64) return true;

        // Проверка hex-формата
        return !token.matches("^[a-f0-9]{64}$");
    }
}