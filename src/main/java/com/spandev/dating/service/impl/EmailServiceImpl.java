package com.spandev.dating.service.impl;

import com.spandev.dating.service.iface.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.messaging.MessagingException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}") // email отправителя из конфига
    private String fromEmail;

    @Override
    public void sendRestorePasswordEmail(String to, String resetLink) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Восстановление пароля - Open25");

            String emailContent = buildEmailContent(resetLink);
            helper.setText(emailContent, true); // true указывает на HTML контент

            mailSender.send(message);
            log.info("Письмо для восстановления пароля отправлено на: {}", to);

        } catch (MessagingException | jakarta.mail.MessagingException e) {
            log.error("Ошибка отправки письма на: {}", to, e);
            throw new RuntimeException("Не удалось отправить письмо", e);
        }
    }

    private String buildEmailContent(String resetLink) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background: #f8f9fa; padding: 20px; text-align: center; }
                    .button { background-color: #007bff; color: white; padding: 12px 24px; 
                             text-decoration: none; border-radius: 5px; display: inline-block; 
                             margin: 20px 0; }
                    .footer { margin-top: 30px; padding-top: 20px; border-top: 1px solid #eee; 
                             font-size: 12px; color: #666; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h2>Восстановление пароля</h2>
                    </div>
                    <p>Здравствуйте!</p>
                    <p>Вы запросили восстановление пароля для вашего аккаунта.</p>
                    <p>Для создания нового пароля перейдите по ссылке:</p>
                    <p style="text-align: center;">
                        <a href="%s" class="button">Восстановить пароль</a>
                    </p>
                    <p>Если кнопка не работает, скопируйте и вставьте в браузер следующую ссылку:</p>
                    <p style="word-break: break-all; background: #f8f9fa; padding: 10px; 
                       border-radius: 5px; font-size: 12px;">%s</p>
                    <div class="footer">
                        <p><strong>Ссылка действительна в течение 1 часа.</strong></p>
                        <p>Если это были не вы, проигнорируйте это письмо.</p>
                        <p>С уважением,<br>Команда Open25</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(resetLink, resetLink);
    }
}
