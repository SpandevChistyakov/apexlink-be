package com.spandev.dating.securityservice.iface;

import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.entity.User;

public interface SecurityUtilService {

    String createAccessToken(User user, Long sessionId);

    User fetchUser(String email);

    AuthResponse buildTokenDto(User user, Long sessionId);
}
