package com.spandev.dating.securityservice.impl;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.securityservice.iface.SecurityUtilService;
import com.spandev.dating.service.iface.MinioService;
import com.spandev.dating.service.iface.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Date;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SecurityUtilServiceImpl implements SecurityUtilService {

    private final PasswordEncoder encoder;

    private final UserService userService;

    private final MinioService minioService;

    private final UserPhotoRepository userPhotoRepository;

    @Value("${security.jwt.token.secret-key:secret-key}")
    private String secretKey;

    @Value("${app.security.jwt.refresh-token-ttl}")
    private Integer ttlRefreshToken;

    @Value("${app.security.jwt.access-token-ttl}")
    private Integer ttlAccessToken;

    @Value("${app.cache.photo-url-ttl}")
    private Integer presignedUrlTtl;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    @Override
    public String createRefreshToken(User user) {

        log.info("Генерация refreshToken для пользователя {}", user.getUuidId());

        String randomPart = generateRandomString();
        String clientToken = user.getId() + "." + randomPart;
        String tokenHash = encoder.encode(clientToken);

        user.setRefreshToken(tokenHash);
        user.setTokenExpires(Instant.now().plusSeconds(ttlRefreshToken));

        return clientToken;
    }

    private String generateRandomString() {

        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Override
    @Transactional(readOnly = true)
    public User fetchUser(String email) {

        log.info("fetchUser Хочу получить пользователя по E-mail {}", email);

        return userService.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Не могу найти пользователя с E-mail " + email));
    }

    @Override
    public String createAccessToken(User user) {

        Date now = new Date();
        Date validity = new Date(now.getTime() + ttlAccessToken);

        Algorithm algorithm = Algorithm.HMAC256(secretKey);

        return JWT.create()
                .withSubject(String.valueOf(user.getUuidId()))
                .withClaim("userId", user.getId())
                .withClaim("avatar", user.getAvatar())
                .withClaim("gender", user.getGender())
                .withIssuer("apexlink.ru")
                .withIssuedAt(now)
                .withExpiresAt(validity)
                .sign(algorithm);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse buildTokenDto(User user) {

        String thumbNailUrl = "default";

        String newAccessToken = createAccessToken(user);
        String newRefreshToken = createRefreshToken(user);

        String userAva = user.getAvatar().equals("default") ? null : user.getAvatar();
        Optional<UserPhoto> avaPhoto = userPhotoRepository.findByUserAndDir(user, user.getAvatar());

        if (avaPhoto.isPresent()) {

            UserPhoto ava = avaPhoto.get();
            String objectName = user.getUuidId() + "/" + userAva + "/" + PhotoSize.AVATAR_HD_2X.getName() + ava.getExtension();
            thumbNailUrl = userAva == null ? null : minioService.generatePresignedUrl(userPhotosBucket, objectName, presignedUrlTtl);
        }

        return new AuthResponse()
                .setUserId(user.getId())
                .setUserName(user.getName())
                .setThumbnailUrl(thumbNailUrl)
                .setRefreshToken(newRefreshToken)
                .setAccessToken(newAccessToken);
    }
}
