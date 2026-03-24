package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.dto.user.UserSessionDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserSession;
import com.spandev.dating.exception.common.ActionNotGrantedException;
import com.spandev.dating.exception.security.NoActiveSessionException;
import com.spandev.dating.exception.security.SessionNotFoundException;
import com.spandev.dating.mapper.UserSessionMapper;
import com.spandev.dating.repository.UserSessionRepository;
import com.spandev.dating.service.iface.UserSessionService;
import com.spandev.dating.service.util.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.spandev.dating.constant.RedisKey.LAST_SEEN_VALUE_PREFIX;
import static com.spandev.dating.constant.RedisKey.LAST_SEEN_ZSET;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserSessionServiceImpl implements UserSessionService {

    private final UserAgentExtractor userAgentExtractor;

    private final HmacUtil hmacUtil;

    private final UserAgentParser userAgentParser;

    private final IpAddressExtractor ipAddressExtractor;

    private final DeviceFingerprintGenerator fingerprintGenerator;

    private final UserSessionRepository sessionRepository;

    private final GeoIpService geoIpService;

    private final UserSessionMapper sessionMapper;

    private final RedisTemplate<String, String> redisTemplateZset;

    private final RedisTemplate<String, String> redisTemplateValue;

    @Value("${app.security.jwt.refresh-token-ttl}")
    private Integer ttlRefreshToken;

    @Value("${app.cache.last-seen-ttl}")
    private Integer lastSeenTtlRedis;

    @Override
    public void updateSession(UserSession session, AuthResponse response, HttpServletRequest httpRequest) {

        String userAgent = userAgentExtractor.extractUserAgent(httpRequest);
        String os = userAgentExtractor.detectOS(userAgent);
        String deviceType = userAgentExtractor.detectDeviceType(userAgent);
        UserAgentParser.BrowserInfo browserInfo = userAgentParser.parseBrowser(userAgent);
        String clientIp = ipAddressExtractor.getClientIp(httpRequest);
        String fingerPrint = fingerprintGenerator.generateFingerprint(httpRequest);
        GeoIpService.GeoData geoData = geoIpService.lookup(clientIp);

        if (!session.getUserAgent().equals(userAgent)) {
            session.setUserAgent(userAgent);
        }
        if (!session.getIpAddress().equals(clientIp)) {
            session.setIpAddress(clientIp);
        }
        if (!session.getDeviceType().equals(deviceType)) {
            session.setDeviceType(deviceType);
        }
        if (!session.getOs().equals(os)) {
            session.setOs(os);
        }
        if (!session.getBrowser().equals(browserInfo.getBrowser())) {
            session.setBrowser(browserInfo.getBrowser());
        }
        if (!session.getBrowserVersion().equals(browserInfo.getVersion())) {
            session.setBrowserVersion(browserInfo.getVersion());
        }
        if (!session.getDeviceFingerprint().equals(fingerPrint)) {
            session.setDeviceFingerprint(fingerPrint);
        }
        if (!session.getCountryCode().equals(geoData.getCountryCode())) {
            session.setCountryCode(geoData.getCountryCode());
        }
        if (!session.getCity().equals(geoData.getCity())) {
            session.setCity(geoData.getCity());
        }

        if (response.getRefreshToken() != null) {

            String newTokenHashed = hmacUtil.hmacForRefreshToken(response.getRefreshToken());

            session
                    .setTokenLastUsedAt(Instant.now())
                    .setRefreshTokenHash(newTokenHashed)
                    .setExpiresAt(Instant.now().plusSeconds(ttlRefreshToken));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<List<UserSessionDto>> getUserSessionData(User currentUser, String refreshToken) {

        List<UserSessionDto> dtoList = new ArrayList<>();
        List<UserSession> sessions = sessionRepository.findByUserAndExpiresAtAfter(currentUser, Instant.now());
        String tokenHash = hmacUtil.hmacForRefreshToken(refreshToken);

        for (UserSession session : sessions) {

            UserSessionDto dto = sessionMapper.toDto(session);
            dto.setCurrentSession(session.getRefreshTokenHash().equals(tokenHash));
            dtoList.add(dto);
        }

        return new ServerResponse<List<UserSessionDto>>().setPayload(dtoList).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public void deleteSession(User currentUser, Long sessionId) {

        UserSession session = sessionRepository.findBySessionId(sessionId);

        if (session == null) {

            throw new SessionNotFoundException();
        }

        if (!session.getUser().getUuidId().equals(currentUser.getUuidId())) {

            throw new ActionNotGrantedException();
        }

        sessionRepository.delete(session);
    }

    @Override
    @Transactional
    public boolean checkAndUpdateSession(Long sessionId) {

        UserSession session = sessionRepository.findBySessionId(sessionId);
        if (session != null && session.getExpiresAt().isAfter(Instant.now())) {

            UUID userUuid = session.getUser().getUuidId();
            long currentTime = Instant.now().getEpochSecond();

            // 1. Сохраняю в ZSet для быстрой выборки для обновления в ES
            redisTemplateZset.opsForZSet().add(
                    LAST_SEEN_ZSET,
                    userUuid.toString(),
                    currentTime
            );

            // 2. Сохраняю отдельно значение для быстрого чтения для страницы поиска и для профиля
            redisTemplateValue.opsForValue().set(
                    LAST_SEEN_VALUE_PREFIX + userUuid,
                    String.valueOf(currentTime),
                    lastSeenTtlRedis,
                    TimeUnit.SECONDS
            );

            return true;
        }

        return false;
    }

    @Override
    @Transactional
    public void deleteOtherSessions(User currentUser, long currentSessionId) {

        UserSession session = sessionRepository.findBySessionId(currentSessionId);
        if (session == null) {

            throw new NoActiveSessionException();
        }

        sessionRepository.deleteAllByUserAndIdNotIn(currentUser, List.of(currentSessionId));
    }

    @Override
    public void deleteAllByUser(User user) {

        sessionRepository.deleteAllByUser(user.getUuidId());
    }
}
