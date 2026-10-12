package com.spandev.dating.service.util;

import com.spandev.dating.service.iface.EmailSender;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.email.provider", havingValue = "mailhog")
public class MailHogEmailSender implements EmailSender {

    private final JavaMailSender mailSender;

    @Value("${app.email.from:noreply@apexlink.ru}")
    private String fromEmail;

    @Value("${app.email.from-name:ApexLink}")
    private String fromName;

    @Override
    public void sendFromNoreply(String to, String subject, String html) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, fromName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);

            mailSender.send(message);

            log.info("MailHog: письмо отправлено на {}: {}", to, subject);

        } catch (Exception e) {
            log.error("MailHog: ошибка отправки письма на {}: {}", to, subject, e);
            throw new RuntimeException("Не удалось отправить письмо через MailHog", e);
        }
    }
}