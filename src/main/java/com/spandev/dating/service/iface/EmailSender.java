package com.spandev.dating.service.iface;

public interface EmailSender {
    void sendFromNoreply(String to, String subject, String html);
}
