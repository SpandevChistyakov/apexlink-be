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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

    @Value("${app.security.jwt.refresh-token-ttl}")
    private Integer ttlRefreshToken;

    @Override
    public void createSession(User user, UserSession session, AuthResponse response, HttpServletRequest httpRequest) {

        updateSession(session, response, httpRequest);
        session.setUser(user);
        sessionRepository.save(session);
    }

    @Override
    public void updateSession(UserSession session, AuthResponse response, HttpServletRequest httpRequest) {

        String newTokenHashed = hmacUtil.hmac(response.getRefreshToken());
        String userAgent = userAgentExtractor.extractUserAgent(httpRequest);
        String os = userAgentExtractor.detectOS(userAgent);
        String deviceType = userAgentExtractor.detectDeviceType(userAgent);

        UserAgentParser.BrowserInfo browserInfo = userAgentParser.parseBrowser(userAgent);
        String clientIp = ipAddressExtractor.getClientIp(httpRequest);
        String fingerPrint = fingerprintGenerator.generateFingerprint(httpRequest);

        GeoIpService.GeoData geoData = geoIpService.lookup(clientIp);
        log.info("getLongitude {}", geoData.getLongitude());
        log.info("getLatitude {}", geoData.getLatitude());

        session
                .setRefreshTokenHash(newTokenHashed)
                .setExpiresAt(Instant.now().plusSeconds(ttlRefreshToken))
                .setUserAgent(userAgent)
                .setIpAddress(clientIp)
                .setDeviceType(deviceType)
                .setOs(os)
                .setBrowser(browserInfo.getBrowser())
                .setBrowserVersion(browserInfo.getVersion())
                .setDeviceFingerprint(fingerPrint)
                .setCountryCode(geoData.getCountryCode())
                .setCity(geoData.getCity());
    }

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<List<UserSessionDto>> getUserSessionData(User currentUser, String refreshToken) {

        List<UserSessionDto> dtoList = new ArrayList<>();
        List<UserSession> sessions = sessionRepository.findAllByUser(currentUser);
        String tokenHash = hmacUtil.hmac(refreshToken);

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

        Optional<UserSession> optSession = sessionRepository.findById(sessionId);
        if (optSession.isPresent() && optSession.get().getExpiresAt().isAfter(Instant.now())) {

            UserSession session = optSession.get();
            session.setUpdatedAt(Instant.now());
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

        sessionRepository.deleteAllByIdNotIn(List.of(currentSessionId));
    }
}
