package com.spandev.dating.securityservice.iface;

import com.spandev.dating.dto.security.AuthResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface TokenService {

    AuthResponse refreshToken(String refreshToken, HttpServletRequest httpRequest);
}
