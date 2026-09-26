package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ChangeEmailRequestDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import jakarta.servlet.http.HttpServletRequest;

public interface ChangeEmailService {

    void processChangeEmailRequest(User currentUser, ChangeEmailRequestDto requestDto, HttpServletRequest httpServletRequest);

    void handleEmailChangeConfirmationCode(User currentUser, ChangeEmailRequestDto requestDto, HttpServletRequest httpRequest);

    ServerResponse<Void> handleCompleteChangeEmail(ChangeEmailRequestDto requestDto, HttpServletRequest httpRequest);

    void handleForceCompleteChangeEmail(User currentUser, HttpServletRequest httpRequest);
}
