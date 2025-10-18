package com.spandev.dating.service.iface;

public interface EmailService {

    void sendNewUserEmail(String to, int token, String login, String pass);

    void sendRestorePasswordEmail(String to, String resetLink);
}
