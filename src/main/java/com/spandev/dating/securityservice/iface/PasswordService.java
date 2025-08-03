package com.spandev.dating.securityservice.iface;

import com.spandev.dating.dto.security.PasswordRestoreDto;
import com.spandev.dating.dto.security.RestorePassDto;
import org.springframework.http.HttpStatus;

public interface PasswordService {

    HttpStatus restorePass(RestorePassDto restorePassDto);

    HttpStatus updatePass(PasswordRestoreDto restoreDto);

    HttpStatus delFromRestorePass(RestorePassDto restorePassDto);
}
