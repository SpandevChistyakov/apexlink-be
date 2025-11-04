package com.spandev.dating.securityservice.iface;

import com.spandev.dating.dto.security.AuthResponse;

public interface TokenService {

    AuthResponse refreshToken(String refreshToken);
}
