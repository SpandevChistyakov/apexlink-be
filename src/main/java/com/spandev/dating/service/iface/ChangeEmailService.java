package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ChangeEmailRequestDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.ChangeEmailRequest;
import com.spandev.dating.entity.User;
import jakarta.servlet.http.HttpServletRequest;

public interface ChangeEmailService {

    ServerResponse<Void> processChangeEmailRequest(User currentUser, ChangeEmailRequestDto requestDto, HttpServletRequest httpServletRequest);

    ServerResponse<Void> handleEmailChangeConfirmationCode(User currentUser, ChangeEmailRequestDto requestDto, HttpServletRequest httpRequest);

    ServerResponse<Void> handleCompleteChangeEmail(ChangeEmailRequestDto requestDto, HttpServletRequest httpRequest);

    void completeEmailChangeAutomatically(ChangeEmailRequest request);

    ServerResponse<Void> handleForceCompleteChangeEmail(User currentUser, HttpServletRequest httpRequest);
}
