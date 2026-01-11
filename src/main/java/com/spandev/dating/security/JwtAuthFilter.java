package com.spandev.dating.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtAuthProvider provider;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();
        log.debug("JwtAuthFilter processing request: {}", path);

        // Для публичных путей пропускаем без проверки токена
        if (isServicePath(path)) {
            log.debug("Public path, skipping JWT validation: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {

            String token = authorizationHeader.substring(7);
            log.debug("JWT token found, validating...");

            try {
                Authentication authentication = provider.validateToken(token);

                if (authentication != null && authentication.isAuthenticated()) {
                    log.info("JWT authentication SUCCESS for user: {}", authentication.getName());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    log.warn("JWT authentication returned null or not authenticated");
                    sendUnauthorized(response, "Invalid token");
                    return;
                }

            } catch (JWTVerificationException e) {
                log.debug("JWT token invalid: {}", e.getMessage());
                sendUnauthorized(response, "Token verification failed");
                return;
            } catch (Exception e) {
                log.error("Unexpected error during JWT validation", e);
                sendUnauthorized(response, "Authentication error");
                return;
            }

        } else {
            // Нет токена - не блокируем запрос, пусть Spring Security сам решит
            // может быть это публичный endpoint или анонимный доступ разрешен
            log.debug("No Bearer token found for path: {}", path);
            // НЕ вызываем sendUnauthorized - пусть запрос идет дальше
        }

        filterChain.doFilter(request, response);
    }

    private void sendUnauthorized(HttpServletResponse response, String message) {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        SecurityContextHolder.clearContext();
        log.debug("Sent 401: {}", message);
    }

    private boolean isServicePath(String path) {
        return path.startsWith("/swagger-ui/")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-resources/")
                || path.startsWith("/webjars/")
                || path.startsWith("/auth/login")
                || path.startsWith("/register/new")
                || path.startsWith("/register/emailAvailable/")
                || path.startsWith("/api/secure/restorePasswordQuery")
                || path.startsWith("/api/secure/restorePassword")
                || path.startsWith("/api/secure/confirmRestore")
                || path.startsWith("/api/secure/validateRestorePasswordToken")
                || path.startsWith("/api/secure/changePassword")
                || path.startsWith("/register/reserve")
                || path.startsWith("/api/email/completeChange")
                || path.startsWith("/ws")
                // ********* тестовые
                // ********* тестовые

                // ******************
                // ******************
//                || path.startsWith("/users/gallery")
                || path.startsWith("/api/users/search")
                || path.startsWith("/api/cache/")
                || path.startsWith("/static/models")
                || path.startsWith("/register/deleteReservedUser")
                || path.startsWith("/allocation")
                || path.startsWith("/auth/refresh");
    }
}