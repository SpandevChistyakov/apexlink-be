package com.spandev.dating.securityservice.iface;

import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.dto.security.CredentialsDto;

public interface LoginService {

    AuthResponse login(CredentialsDto credentialsDto);

    void deleteRefreshToken(Long userId);
}
