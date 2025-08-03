package com.spandev.dating.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.spandev.dating.entity.Role;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.UserService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthProvider {

    @Value("${security.jwt.token.secret-key:secret-key}")
    private String secretKey;

    private final UserService userService;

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

            if (mbUser.isEmpty()) {

                throw new BadCredentialsException("ОШИБКА! Токен невалидный");
            }

            List<Role> roleList = mbUser.map(this::getRoleList).orElse(null);

            Collection<? extends GrantedAuthority> authorities = roleList.stream().map(role -> new SimpleGrantedAuthority(role.getRole())).toList();

            return new UsernamePasswordAuthenticationToken(mbUser.get(), null, authorities);
        } catch (BadCredentialsException | JWTVerificationException e) {

            log.error("ОШИБКА! Невалидный токен: {}", e.getMessage());

            throw new JWTVerificationException("ОШИБКА! Невалидный токен: " + e.getMessage());
        }
    }

    private List<Role> getRoleList(User user) {

        return user.getRoleList();
    }
}
