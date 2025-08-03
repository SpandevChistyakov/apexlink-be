package com.spandev.dating.securityservice.iface;

import com.spandev.dating.dto.security.TokenPairDto;

public interface TokenService {

    TokenPairDto refreshToken(String login, String refreshToken);
}
