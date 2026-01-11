package com.spandev.dating.securityservice.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.ChangePassDto;
import com.spandev.dating.dto.security.RestorePassDto;

public interface PasswordService {

    ServerResponse<Void> handleRestorePassQuery(RestorePassDto restorePassDto);

    ServerResponse<Void> validateRestorePasswordToken(String token);

    ServerResponse<Void> changePassword(ChangePassDto changePassDto);
}
