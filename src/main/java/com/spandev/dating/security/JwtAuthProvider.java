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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthProvider implements AuthenticationProvider {

    private final UserService userService;

    private final AppUserDetailsService appUserDetailsService;

    private final AppUserDetailsService userDetailsService;

    private final PasswordEncoder passwordEncoder;

    @Value("${security.jwt.token.secret-key:secret-key}")
    private String secretKey;

//    @PostConstruct
//    protected void init() {
//
//        secretKey = Base64.getEncoder().encodeToString(secretKey.getBytes());
//    }

    @Transactional(readOnly = true)
    public Authentication validateToken(String token) {

        try {

            Algorithm algorithm = Algorithm.HMAC256(secretKey);

            JWTVerifier verifier = JWT.require(algorithm).build();

            DecodedJWT decoded = verifier.verify(token);

            Optional<User> mbUser = userService.findByLogin(decoded.getSubject());

            UserDetails user = appUserDetailsService.loadUserByUsername(decoded.getSubject());

            if (user == null || mbUser.isEmpty()) {

                throw new BadCredentialsException("ОШИБКА! Токен невалидный");
            }

            userService.updLastActive(mbUser.get().getId());

            return new UsernamePasswordAuthenticationToken(mbUser.get(), null, user.getAuthorities());
        } catch (BadCredentialsException | JWTVerificationException e) {

            log.error("ОШИБКА! Невалидный токен: {}", e.getMessage());

            throw new JWTVerificationException("ОШИБКА! Невалидный токен: " + e.getMessage());
        }
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {

        UserDetails user = userDetailsService.loadUserByUsername(authentication.getName());
        log.info("user.getAuthorities() {}", user.getAuthorities());

        return auth(authentication, user);
    }

    @Override
    public boolean supports(Class<?> authentication) {

        return UsernamePasswordAuthenticationToken
                .class
                .isAssignableFrom(authentication);
    }

    private UsernamePasswordAuthenticationToken auth(Authentication authentication, UserDetails user) {

        boolean passMatches = passwordEncoder.matches((CharSequence) authentication.getCredentials(), user.getPassword());

        boolean uNameMatches = user.getUsername().equals(authentication.getName());

        if (uNameMatches && passMatches) {

            return new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword(), user.getAuthorities());
        } else {

            throw new BadCredentialsException("Неверное имя пользователя или пароль!");
        }
    }
}
