package com.spandev.dating.securityservice.impl;

import com.spandev.dating.dto.security.TokenPairDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.securityservice.iface.SecurityUtilService;
import com.spandev.dating.securityservice.iface.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenServiceImpl implements TokenService {

    private final PasswordEncoder encoder;

    private final SecurityUtilService utilService;

    @Override
    @Transactional
    public TokenPairDto refreshToken(String login, String refreshToken) {

        TokenPairDto dto = new TokenPairDto();

        User user = utilService.fetchUser(login);

        refreshTokenIsValid(refreshToken, user);

        String newAccessToken = utilService.createAccessToken(user.getLogin());
        String newRefreshToken = utilService.createRefreshToken(user);

        dto = new TokenPairDto()
                .setRefreshToken(newRefreshToken)
                .setAccessToken(newAccessToken);

        return dto;
    }

    private void refreshTokenIsValid(String refreshToken, User user) {

        if (refreshToken == null) {

            throw new BadCredentialsException("ОШИБКА! Невалидный refreshToken");
        }

        boolean tokenMatches = encoder.matches(refreshToken, user.getRefreshToken());

        boolean tokenExpired = user.getTokenExpires().isBefore(LocalDateTime.now());

        if (!tokenMatches || tokenExpired) {

            throw new BadCredentialsException("ОШИБКА! Невалидный refreshToken");
        }
    }
}
