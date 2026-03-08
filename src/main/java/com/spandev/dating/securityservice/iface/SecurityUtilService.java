package com.spandev.dating.securityservice.iface;

import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserSession;

public interface SecurityUtilService {

    String createAccessToken(User user, Long sessionId);

    User fetchUser(String email);

    AuthResponse buildTokenDto(UserSession session, String queryType);
}
