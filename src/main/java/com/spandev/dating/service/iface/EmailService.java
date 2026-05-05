package com.spandev.dating.service.iface;

import com.spandev.dating.dto.staffUser.StaffUserDto;
import com.spandev.dating.entity.User;

public interface EmailService {

    void sendNewUserEmail(String to, String token, String pass);

    void sendNewStaffUserEmail(StaffUserDto staffUserDto, String pass);

    void sendRestorePasswordEmail(String to, String token);

    void sendChangeEmailRequest(String to, String token);

    void sendChangeEmailNotificationToOldMail(User user, String confirmToken, String cancelToken, String newEmail, String oldEmail);

    void sendChangePasswordInstruction(String to, String confirmToken, String cancelToken);
}
