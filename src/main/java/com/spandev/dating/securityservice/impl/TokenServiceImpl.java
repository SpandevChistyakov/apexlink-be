package com.spandev.dating.securityservice.impl;

import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.entity.UserSession;
import com.spandev.dating.exception.security.NoActiveSessionException;
import com.spandev.dating.exception.security.RefreshTokenExpiredException;
import com.spandev.dating.repository.UserSessionRepository;
import com.spandev.dating.securityservice.iface.SecurityUtilService;
import com.spandev.dating.securityservice.iface.TokenService;
import com.spandev.dating.service.iface.UserSessionService;
import com.spandev.dating.service.util.HmacUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static com.spandev.dating.constant.Constants.REFRESH_TOKEN_ACTION;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenServiceImpl implements TokenService {

    private final SecurityUtilService utilService;

    private final UserSessionService sessionService;

    private final UserSessionRepository sessionRepository;

    private final HmacUtil hmacUtil;

    @Override
    @Transactional
    public AuthResponse refreshToken(String rawRefreshToken, HttpServletRequest httpRequest) {

        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new NoActiveSessionException();
        }
        String tokenHash = hmacUtil.hmacForRefreshToken(rawRefreshToken);

        UserSession session = sessionRepository.findByRefreshTokenHash(tokenHash)
                .orElseThrow(NoActiveSessionException::new);
        if (session.getExpiresAt().isBefore(Instant.now())) {

            throw new RefreshTokenExpiredException();
        }

        AuthResponse response = utilService.buildTokenDto(session, REFRESH_TOKEN_ACTION);
        sessionService.updateSession(session, response, httpRequest);

        return response;
    }

}
