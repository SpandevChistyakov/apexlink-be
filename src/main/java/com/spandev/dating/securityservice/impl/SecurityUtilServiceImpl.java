package com.spandev.dating.securityservice.impl;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.spandev.dating.entity.User;
import com.spandev.dating.securityservice.iface.SecurityUtilService;
import com.spandev.dating.service.iface.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Slf4j
public class SecurityUtilServiceImpl implements SecurityUtilService {

    private final PasswordEncoder encoder;

    private final UserService userService;

    @Value("${security.jwt.token.secret-key:secret-key}")
    private String secretKey;

    @Value("${ttl.token.refresh}")
    private Integer ttlRefreshToken;

    @Value("${ttl.token.access}")
    private Integer ttlAccessToken;

    @Override
    public String createRefreshToken(User user) {

        log.info("Генерация refreshToken для пользователя {}", user.getLogin());

        String randomPart = generateRandomString();
        String clientToken = user.getId() + "." + randomPart;
        String tokenHash = encoder.encode(clientToken);

        user.setRefreshToken(tokenHash);
        user.setTokenExpires(LocalDateTime.now().plusSeconds(ttlRefreshToken));

        return clientToken;
    }

    private String generateRandomString() {

        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Override
    public User fetchUser(String loginOrMail) {

        return loginOrMail.contains("@") ? fetchByEmail(loginOrMail) : fetchByLogin(loginOrMail);
    }

    private User fetchByEmail(String mail) {

        log.info("fetchUser Хочу получить пользователя по E-mail {}", mail);

        return userService.findByEmail(mail)
                .orElseThrow(() -> new NoSuchElementException("Не могу найти пользователя с E-mail " + mail));
    }

    private User fetchByLogin(String login) {

        log.info("fetchUser Хочу получить пользователя по логину {}", login);

        return userService.findByLogin(login)
                .orElseThrow(() -> new NoSuchElementException("Не могу найти пользователя с логином " + login));
    }

    @Override
    public String createAccessToken(User user) {

        Date now = new Date();
        Date validity = new Date(now.getTime() + ttlAccessToken);

        Algorithm algorithm = Algorithm.HMAC256(secretKey);

        return JWT.create()
                .withSubject(user.getLogin())
                .withClaim("userId", user.getId())
                .withClaim("avatar", user.getAvatar())
                .withClaim("gender", user.getGender())
                .withIssuer("open25.ru")
                .withIssuedAt(now)
                .withExpiresAt(validity)
                .sign(algorithm);
    }
}
