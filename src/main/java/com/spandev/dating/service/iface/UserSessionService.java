package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.dto.user.UserSessionDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserSession;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

public interface UserSessionService {

    void updateSession(UserSession session, AuthResponse response, HttpServletRequest httpRequest);

    void createSession(User user, UserSession session, AuthResponse response, HttpServletRequest httpRequest);

    ServerResponse<List<UserSessionDto>> getUserSessionData(User currentUser, String refreshToken);

    void deleteSession(User currentUser, Long sessionId);

    boolean checkAndUpdateSession(Long sessionId);

    void deleteOtherSessions(User currentUser, long currentSessionId);

    void deleteAllByUser(User user);
}
