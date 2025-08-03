package com.spandev.dating.securityservice.iface;

import com.spandev.dating.dto.security.CredentialsDto;
import com.spandev.dating.dto.security.TokenPairDto;

public interface LoginService {

    TokenPairDto login(CredentialsDto credentialsDto);
}
