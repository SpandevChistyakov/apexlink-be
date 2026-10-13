package com.spandev.dating.securityservice.impl;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.entity.UserSession;
import com.spandev.dating.enums.AccessType;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.securityservice.iface.SecurityUtilService;
import com.spandev.dating.service.iface.S3StorageService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.UserUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.NoSuchElementException;
import java.util.Optional;

import static com.spandev.dating.constant.Constants.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class SecurityUtilServiceImpl implements SecurityUtilService {

    private final UserUtil util;

    private final S3StorageService storageService;

    private final UserPhotoRepository userPhotoRepository;

    private final HmacUtil hmacUtil;

    @Value("${app.security.jwt.secret}")
    private String secretKey;

    @Value("${app.security.jwt.access-token-ttl}")
    private Integer ttlAccessToken;

    @Value("${app.cache.photo-url-ttl}")
    private Integer presignedUrlTtl;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    private String generateRandomString() {

        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Override
    public User fetchUser(String email) {

        log.info("fetchUser Хочу получить пользователя по E-mail {}", email);

        return util.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Не могу найти пользователя с E-mail " + email));
    }

    @Override
    public String createAccessToken(User user, Long sessionId) {

        Date now = new Date();
        Date validity = new Date(now.getTime() + ttlAccessToken);
        Algorithm algorithm = Algorithm.HMAC256(secretKey);

        com.auth0.jwt.JWTCreator.Builder builder = JWT.create()
                .withSubject(String.valueOf(user.getUuidId()))
                .withClaim("sessionId", sessionId)
                .withClaim("avatar", user.getAvatar())
                .withClaim("name", user.getName())
                .withClaim("gender", user.getGender().getId())
                .withClaim("roleId", user.getAccessType().getId())
                .withClaim("roleName", user.getAccessType().name())
                .withIssuer("apexlink.ru")
                .withIssuedAt(now)
                .withExpiresAt(validity);

        if (AccessType.APP_USER.equals(user.getAccessType())) {

            String premium = user.getPremium().isAfter(Instant.now()) ? "y" : "n";
            builder.withClaim("premium", premium);

            String verified = user.getVerified() ? "y" : "n";
            builder.withClaim("verified", verified);
        }

        return builder.sign(algorithm);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse buildTokenDto(UserSession session, String queryType) {

        String thumbNailUrl = DEFAULT_AVATAR;
        User user = session.getUser();

        String newAccessToken = createAccessToken(user, session.getId());
        String newRefreshToken = getNewRefreshToken(session, queryType);

        String userAva = user.getAvatar().equals(DEFAULT_AVATAR) ? null : user.getAvatar();
        Optional<UserPhoto> avaPhoto = userPhotoRepository.findByUserAndDir(user, user.getAvatar());

        if (avaPhoto.isPresent()) {

            UserPhoto ava = avaPhoto.get();
            String rootDir = hmacUtil.sha256(String.valueOf(user.getUuidId()));
            String objectName = rootDir + "/" + userAva + "/" + PhotoSize.AVATAR_HD_2X.getName() + ava.getExtension();
            thumbNailUrl = userAva == null ? null : storageService.generatePresignedUrl(userPhotosBucket, objectName, presignedUrlTtl);
        }

        return new AuthResponse()
                .setUserId(user.getId())
                .setUserName(user.getName())
                .setThumbnailUrl(thumbNailUrl)
                .setRefreshToken(newRefreshToken)
                .setProfileBlocked(user.getDeletedAt() != null)
                .setAccessToken(newAccessToken);
    }

    private String getNewRefreshToken(UserSession session, String queryType) {

        log.info("Тип запроса: {}", queryType);
        String newToken = null;
        boolean needToUpdate = session.getTokenLastUsedAt()
                .plusSeconds(REFRESH_ROTATION_INTERVAL)
                .isBefore(Instant.now());
        log.info("Токен нужно обновить: {}", needToUpdate);
        if (queryType.equals(LOGIN_ACTION) || needToUpdate) {

            newToken = generateRandomString();
            log.info("Генерирую новый токен: {}", newToken);
        }

        return newToken;
    }
}
