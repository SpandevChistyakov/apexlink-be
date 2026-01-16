package com.spandev.dating.securityservice.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.dto.security.CredentialsDto;
import com.spandev.dating.entity.User;
import jakarta.servlet.http.HttpServletRequest;

public interface LoginService {

    ServerResponse<AuthResponse> login(CredentialsDto credentialsDto, HttpServletRequest httpRequest);

    void deleteRefreshToken(User currentUser, String refreshToken);
}
