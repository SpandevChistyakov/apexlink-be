package com.spandev.dating.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthProvider implements AuthenticationProvider {

    private final UserService userService;
    private final AppUserDetailsService appUserDetailsService;

    @Value("${security.jwt.token.secret-key:secret-key}")
    private String secretKey;

    @Transactional(readOnly = true)
    public Authentication validateToken(String token) {
        log.debug("Validating JWT token...");

        try {
            Algorithm algorithm = Algorithm.HMAC256(secretKey);
            JWTVerifier verifier = JWT.require(algorithm).build();
            DecodedJWT decoded = verifier.verify(token);

            String userUuid = decoded.getSubject();
            log.debug("JWT subject (userUuid): {}", userUuid);

            Optional<User> mbUser = userService.findByUuidId(UUID.fromString(userUuid));

            if (mbUser.isEmpty()) {
                log.error("User not found for UUID: {}", userUuid);
                throw new BadCredentialsException("User not found");
            }

            User user = mbUser.get();
            log.debug("User found: {} ({})", user.getEmailHash(), user.getUuidId());

            // Создаем authorities для пользователя
            Collection<GrantedAuthority> authorities = getAuthorities(user);
            log.debug("User authorities: {}", authorities);

            // Создаем Authentication с пользователем и authorities
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    user, // principal - сам User объект
                    token, // credentials - токен
                    authorities // authorities - роли пользователя
            );

            log.info("JWT authentication SUCCESS for user: {}", user.getEmailHash());
            return auth;

        } catch (JWTVerificationException e) {
            log.error("JWT verification failed: {}", e.getMessage());
            throw new JWTVerificationException("Invalid JWT token: " + e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error during JWT validation: {}", e.getMessage());
            throw new BadCredentialsException("JWT validation error", e);
        }
    }

    private Collection<GrantedAuthority> getAuthorities(User user) {
        Collection<GrantedAuthority> authorities = new ArrayList<>();

        if (user.getRoleList() != null) {
            // Добавляем роли
            user.getRoleList().forEach(role -> {
                String roleName = role.getRoleName();
                if (!roleName.startsWith("ROLE_")) {
                    roleName = "ROLE_" + roleName;
                }
                authorities.add(new SimpleGrantedAuthority(roleName.toUpperCase()));

                // Добавляем authorities из authorityList если есть
                if (role.getAuthorityList() != null) {
                    role.getAuthorityList().forEach(authority -> {
                        authorities.add(new SimpleGrantedAuthority(authority.getAuthority().toUpperCase()));
                    });
                }
            });
        }

        if (authorities.isEmpty()) {
            log.warn("User {} has no authorities, using default ROLE_SIMPLE", user.getEmailHash());
            authorities.add(new SimpleGrantedAuthority("ROLE_SIMPLE"));
        }

        log.info("User {} authorities: {}", user.getEmailHash(), authorities);
        return authorities;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        // Этот метод используется для username/password аутентификации
        // Для JWT он не должен вызываться!
        log.warn("Username/password authenticate() called for JWT provider - this should not happen!");
        throw new UnsupportedOperationException("JWT provider does not support username/password authentication");
    }

    @Override
    public boolean supports(Class<?> authentication) {
        // Поддерживаем только JWT аутентификацию через наш фильтр
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}