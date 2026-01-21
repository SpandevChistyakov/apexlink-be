package com.spandev.dating.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.exception.security.NoActiveSessionException;
import com.spandev.dating.service.iface.UserSessionService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class SessionValidationFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;

    private final FilterUtils filterUtils;

    private final UserSessionService sessionService;

    @Value("${security.jwt.token.secret-key:secret-key}")
    private String secretKey;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // 1. Пропускаем публичные эндпоинты
        String path = request.getRequestURI();
        if (filterUtils.isServicePath(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Извлекаем токен из запроса
        String accessToken = extractAccessToken(request);

        if (accessToken == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Декодируем JWT
        Algorithm algorithm = Algorithm.HMAC256(secretKey);
        JWTVerifier verifier = JWT.require(algorithm).build();
        DecodedJWT decoded = verifier.verify(accessToken);
        Claim sessionId = decoded.getClaim("sessionId");

        if (sessionId == null) {
            // Старый формат токена без sessionId
            filterChain.doFilter(request, response);
            return;
        }

        // 4. Проверяем сессию в БД/кэше
        try {
            boolean isValid = sessionService.checkAndUpdateSession(sessionId.asLong());

            if (!isValid) {
                log.warn("Session {} is invalid or terminated", sessionId);
                throw new NoActiveSessionException();
            }

        } catch (NoActiveSessionException e) {
            // Обрабатываем исключение и возвращаем нужный ответ
            handleNoActiveSessionException(response, e);
            return; // Прерываем цепочку фильтров
        } catch (Exception e) {
            log.error("Session validation error", e);
            // В случае других ошибок - пропускаем
        }

        // 5. Продолжаем цепочку фильтров
        filterChain.doFilter(request, response);
    }

    private String extractAccessToken(HttpServletRequest request) {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private void handleNoActiveSessionException(
            HttpServletResponse response,
            NoActiveSessionException e) throws IOException {

        log.warn("Сессия отсутствует: {}", e.getMessage());

        ServerResponse<Void> serverResponse = new ServerResponse<Void>()
                .setStatus(com.spandev.dating.service.util.Status.UNAUTHORIZED);

        // Устанавливаем статус и заголовки
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Сериализуем ServerResponse в JSON
        objectMapper.writeValue(response.getWriter(), serverResponse);
    }
}