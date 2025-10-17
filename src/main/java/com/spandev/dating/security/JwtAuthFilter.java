package com.spandev.dating.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter implements Filter {

    private final JwtAuthProvider provider;

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws ServletException, IOException {

        String path = ((HttpServletRequest) servletRequest).getRequestURI();

        if (isServicePath(path)) {

            filterChain.doFilter(servletRequest, servletResponse);
            return;
        }

        String authorizationHeader = ((HttpServletRequest) servletRequest).getHeader(HttpHeaders.AUTHORIZATION);

        if (authorizationHeader != null) {

            String[] parts = authorizationHeader.split(" ");

            if (parts.length == 2 && "Bearer".equalsIgnoreCase(parts[0])) {

                String token = parts[1];
                try {
                    Authentication authentication = provider.validateToken(token);
                    log.info("authentication.getAuthorities() {}", authentication.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } catch (JWTVerificationException e) {

//                    if(path.matches("^/users/profileData/[A-Za-z0-9]+$")){
//
//                        filterChain.doFilter(servletRequest, servletResponse);
//                        return;
//                    }

                    log.debug("JWT токен недействителен: {}", e.getMessage());
                    refreshToken(servletResponse);
                    return;
                }
            } else {

                log.debug("Строка токена должна содержать 2 части, первая должна быть Bearer");
                refreshToken(servletResponse);
                return;
            }
        } else {

            log.debug("ОШИБКА! Отсутствует заголовок Authorization");
            refreshToken(servletResponse);
            return;
        }

        filterChain.doFilter(servletRequest, servletResponse);
    }

    private void refreshToken(ServletResponse servletResponse) {

        ((HttpServletResponse) servletResponse).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        SecurityContextHolder.clearContext();
    }

    private boolean isServicePath(String path) {

        return path.startsWith("/swagger-ui/")
                || path.startsWith("/swagger-ui/index.html")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-resources/")
                || path.startsWith("/webjars/")
                || path.startsWith("/auth/login")
                || path.startsWith("/register/new")
                || path.startsWith("/register/loginAvailable/")
                || path.startsWith("/register/emailAvailable/")
                || path.startsWith("/secure/restorePassQuery")
                || path.startsWith("/secure/confirmRestore")
                || path.startsWith("/secure/validateResetPassToken")
                || path.startsWith("/secure/changePassword")
                || path.startsWith("/register/reserve")
                || path.startsWith("/ws")
                || path.startsWith("/users/gallery")
                || path.startsWith("/cache/")
//                || path.matches("^/users/profileData/\\d+$")
                || path.startsWith("/static")
                || path.startsWith("/register/deleteReservedUser")
                || path.startsWith("/citiesUpload")
                || path.startsWith("/allocation")
                || path.startsWith("/auth/refresh");
    }
}
