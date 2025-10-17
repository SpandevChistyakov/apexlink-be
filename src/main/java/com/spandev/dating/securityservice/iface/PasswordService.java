package com.spandev.dating.securityservice.iface;

import com.spandev.dating.dto.security.ChangePassDto;
import com.spandev.dating.dto.security.RestorePassDto;
import org.springframework.http.HttpStatus;

public interface PasswordService {

    HttpStatus restorePass(RestorePassDto restorePassDto);

    HttpStatus validateResetPassToken(String token);

    HttpStatus changePassword(ChangePassDto changePassDto);
}
