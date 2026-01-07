package com.spandev.dating.service.iface;

import com.spandev.dating.entity.User;

public interface EmailService {

    void sendNewUserEmail(String to, int token, String pass);

    void sendRestorePasswordEmail(String to, String resetLink);

    void sendChangeEmailRequest(String to, int token);

    void sendChangeEmailNotificationToOldMail(User user, String confirmToken, String cancelToken, String newEmail, String oldEmail);
}
