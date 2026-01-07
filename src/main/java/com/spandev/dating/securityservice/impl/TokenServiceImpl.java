package com.spandev.dating.securityservice.impl;

import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.securityservice.iface.SecurityUtilService;
import com.spandev.dating.securityservice.iface.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static com.spandev.dating.constant.Constants.TOKEN_REFRESH_ERROR;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenServiceImpl implements TokenService {

    private final PasswordEncoder encoder;

    private final SecurityUtilService utilService;

    private final UserRepository userRepository;

    @Value("${app.security.jwt.refresh-token-ttl}")
    private Integer ttlRefreshToken;

    @Override
    @Transactional
    public AuthResponse refreshToken(String refreshToken) {

        return validateRefreshToken(refreshToken);
    }

    public AuthResponse validateRefreshToken(String clientToken) {

        try {
            // 1. Извлекаем userId из токена
            String[] parts = clientToken.split("\\.");
            if (parts.length != 2) {
                log.info("ERROR! RefreshToken. Неверный формат токена");
                return new AuthResponse().setErrorMessage(TOKEN_REFRESH_ERROR);
            }

            Long userId = Long.parseLong(parts[0]);

            // 2. Ищем пользователя в БД
            Optional<User> mbUser = userRepository.findById(userId);
            if (mbUser.isEmpty()) {
                log.info("ERROR! Пользователь с ID {} не найден", userId);
                return new AuthResponse().setErrorMessage(TOKEN_REFRESH_ERROR);
            }

            User user = mbUser.get();

            // 3. Проверяем хеш
            if (!encoder.matches(clientToken, user.getRefreshToken())) {
                log.info("ERROR! RefreshToken. Неверный токен");
                return new AuthResponse().setErrorMessage(TOKEN_REFRESH_ERROR);
            }

            // 4. Проверяем срок действия
            if (user.getTokenExpires().isBefore(Instant.now())) {
                log.info("ERROR! RefreshToken. Срок действия токена истёк");
                return new AuthResponse().setErrorMessage(TOKEN_REFRESH_ERROR);
            }

            AuthResponse response = utilService.buildTokenDto(user);

            user.setRefreshToken(encoder.encode(response.getRefreshToken()));
            user.setTokenExpires(Instant.now().plusSeconds(ttlRefreshToken));
            userRepository.save(user);

            return response;

        } catch (Exception e) {
            log.warn("ERROR! RefreshToken. Ошибка обновления токена: {}", e.getMessage());
            return new AuthResponse().setErrorMessage(TOKEN_REFRESH_ERROR);
        }
    }
}
