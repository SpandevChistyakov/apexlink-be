package com.spandev.dating.service.iface;

public interface EmailService {

    void sendRestorePasswordEmail(String to, String resetLink);
}
