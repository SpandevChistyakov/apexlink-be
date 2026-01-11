package com.spandev.dating.securityservice.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.ChangePassDto;
import com.spandev.dating.entity.User;

public interface ChangePasswordService {

    ServerResponse<Void> handleChangePasswordRequest(User currentUser, ChangePassDto changePassDto);

    ServerResponse<Void> handleChangePassword(ChangePassDto changePassDto);
}
