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

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendNewUserEmail(String to, int token, String pass) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Добро пожаловать в Open25! Ваши учетные данные");

            String emailContent = buildNewUserEmailContent(to, token, pass);
            helper.setText(emailContent, true);

            mailSender.send(message);
            log.info("Письмо с учетными данными для нового пользователя отправлено на: {}", to);

        } catch (MessagingException | jakarta.mail.MessagingException e) {
            log.error("Ошибка отправки письма на: {}", to, e);
            throw new RuntimeException("Не удалось отправить письмо", e);
        }
    }

    private String buildNewUserEmailContent(String email, int token, String pass) {
        return """
        <!DOCTYPE html>
        <html lang="ru">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Добро пожаловать в Open25!</title>
            <style>
                * {
                    margin: 0;
                    padding: 0;
                    box-sizing: border-box;
                }
                body {
                    font-family: 'Arial', 'Helvetica Neue', Helvetica, sans-serif;
                    line-height: 1.6;
                    color: #333333;
                    background: linear-gradient(135deg, #FF7FCF 0%%, #5D90FF 100%%);
                    margin: 0;
                    padding: 20px;
                    min-height: 100vh;
                }
                .container {
                    max-width: 600px;
                    margin: 0 auto;
                    background: white;
                    border-radius: 16px;
                    overflow: hidden;
                    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
                }
                .header {
                    background: linear-gradient(135deg, #FF3A99 0%%, #2A64E8 100%%);
                    padding: 40px 30px;
                    text-align: center;
                    color: white;
                }
                .header h1 {
                    font-size: 28px;
                    font-weight: bold;
                    margin-bottom: 10px;
                }
                .header p {
                    font-size: 16px;
                    opacity: 0.9;
                }
                .content {
                    padding: 40px 30px;
                }
                .welcome-text {
                    text-align: center;
                    margin-bottom: 30px;
                    font-size: 16px;
                    color: #555555;
                }
                .credentials-card {
                    background: #f8f9ff;
                    border-radius: 12px;
                    padding: 30px;
                    margin: 30px 0;
                    border: 2px solid #e8eeff;
                }
                .credential-row {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    padding: 15px 0;
                    border-bottom: 1px solid #e8eeff;
                }
                .credential-row:last-child {
                    border-bottom: none;
                }
                .credential-label {
                    font-weight: 600;
                    color: #555555;
                    font-size: 14px;
                }
                .credential-value {
                    font-weight: bold;
                    color: #2A64E8;
                    font-size: 16px;
                }
                .token-section {
                    text-align: center;
                    margin: 30px 0;
                }
                .token-label {
                    font-size: 14px;
                    color: #666666;
                    margin-bottom: 10px;
                }
                .token-value {
                    font-size: 32px;
                    font-weight: bold;
                    color: #FF3A99;
                    letter-spacing: 3px;
                    background: #fff0f7;
                    padding: 15px;
                    border-radius: 8px;
                    border: 2px dashed #FF7FCF;
                }
                .security-notice {
                    background: #fff0f7;
                    border-left: 4px solid #FF3A99;
                    padding: 20px;
                    border-radius: 8px;
                    margin: 25px 0;
                }
                .security-notice h3 {
                    color: #FF3A99;
                    margin-bottom: 10px;
                    font-size: 16px;
                }
                .security-notice ul {
                    padding-left: 20px;
                    color: #666666;
                }
                .security-notice li {
                    margin-bottom: 8px;
                }
                .action-button {
                    display: block;
                    width: 100%%;
                    background: linear-gradient(135deg, #FF3A99 0%%, #2A64E8 100%%);
                    color: white;
                    text-align: center;
                    padding: 16px;
                    border-radius: 8px;
                    text-decoration: none;
                    font-weight: bold;
                    font-size: 16px;
                    margin: 25px 0;
                    border: none;
                    cursor: pointer;
                }
                .footer {
                    text-align: center;
                    padding: 30px;
                    background: #f8f9ff;
                    color: #666666;
                    font-size: 12px;
                    border-top: 1px solid #e8eeff;
                }
                .brand {
                    color: #FF3A99;
                    font-weight: bold;
                }
                @media (max-width: 600px) {
                    .content {
                        padding: 30px 20px;
                    }
                    .header {
                        padding: 30px 20px;
                    }
                    .credentials-card {
                        padding: 20px;
                    }
                    .credential-row {
                        flex-direction: column;
                        align-items: flex-start;
                        gap: 5px;
                    }
                }
            </style>
        </head>
        <body>
            <div class="container">
                <div class="header">
                    <h1>Добро пожаловать в Open25! 🎉</h1>
                    <p>Рады приветствовать вас в нашем сообществе</p>
                </div>
                
                <div class="content">
                    <div class="welcome-text">
                        <p>Ваш аккаунт успешно создан. Вот данные для входа:</p>
                    </div>
                    
                    <div class="credentials-card">
                        <div class="credential-row">
                            <span class="credential-label">Email для входа:</span>
                            <span class="credential-value">%s</span>
                        </div>
                        <div class="credential-row">
                            <span class="credential-label">Пароль:</span>
                            <span class="credential-value">%s</span>
                        </div>
                    </div>
                    
                    <div class="token-section">
                        <div class="token-label">Код подтверждения для активации аккаунта:</div>
                        <div class="token-value">%05d</div>
                    </div>
                    
                    <div class="security-notice">
                        <h3>🔒 Важная информация о безопасности:</h3>
                        <ul>
                            <li>Для входа используйте указанный выше email и пароль</li>
                            <li>Сохраните эти данные в надежном месте</li>
                            <li>Никому не передавайте пароль и код подтверждения</li>
                            <li>Код подтверждения действителен в течение 5 минут</li>
                            <li>Рекомендуем сменить пароль после первого входа</li>
                        </ul>
                    </div>
                    
                    <p style="text-align: center; color: #666666; font-size: 14px;">
                        Для активации аккаунта введите полученный код в приложении Open25.
                    </p>
                </div>
                
                <div class="footer">
                    <p>Это письмо отправлено автоматически. Пожалуйста, не отвечайте на него.</p>
                    <p>&copy; 2024 <span class="brand">Open25</span>. Все права защищены.</p>
                </div>
            </div>
        </body>
        </html>
        """.formatted(email, pass, token);
    }

    @Override
    public void sendRestorePasswordEmail(String to, String resetLink) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("Восстановление пароля - Open25");

            String emailContent = buildRestorePasswordContent(resetLink);
            helper.setText(emailContent, true);

            mailSender.send(message);
            log.info("Письмо для восстановления пароля отправлено на: {}", to);

        } catch (MessagingException | jakarta.mail.MessagingException e) {
            log.error("Ошибка отправки письма на: {}", to, e);
            throw new RuntimeException("Не удалось отправить письмо", e);
        }
    }

    private String buildRestorePasswordContent(String resetLink) {
        return """
        <!DOCTYPE html>
        <html lang="ru">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Восстановление пароля - Open25</title>
            <style>
                * {
                    margin: 0;
                    padding: 0;
                    box-sizing: border-box;
                }
                body {
                    font-family: 'Arial', 'Helvetica Neue', Helvetica, sans-serif;
                    line-height: 1.6;
                    color: #333333;
                    background: linear-gradient(135deg, #FF7FCF 0%%, #5D90FF 100%%);
                    margin: 0;
                    padding: 20px;
                    min-height: 100vh;
                }
                .container {
                    max-width: 600px;
                    margin: 0 auto;
                    background: white;
                    border-radius: 16px;
                    overflow: hidden;
                    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
                }
                .header {
                    background: linear-gradient(135deg, #FF3A99 0%%, #2A64E8 100%%);
                    padding: 40px 30px;
                    text-align: center;
                    color: white;
                }
                .header h1 {
                    font-size: 28px;
                    font-weight: bold;
                    margin-bottom: 10px;
                }
                .header p {
                    font-size: 16px;
                    opacity: 0.9;
                }
                .content {
                    padding: 40px 30px;
                }
                .message {
                    text-align: center;
                    margin-bottom: 30px;
                    color: #555555;
                    font-size: 16px;
                }
                .action-section {
                    text-align: center;
                    margin: 30px 0;
                }
                .action-button {
                    display: inline-block;
                    background: linear-gradient(135deg, #FF3A99 0%%, #2A64E8 100%%);
                    color: white;
                    text-decoration: none;
                    padding: 16px 40px;
                    border-radius: 8px;
                    font-weight: bold;
                    font-size: 16px;
                    margin: 20px 0;
                    box-shadow: 0 4px 15px rgba(42, 100, 232, 0.3);
                    transition: transform 0.2s, box-shadow 0.2s;
                }
                .action-button:hover {
                    transform: translateY(-2px);
                    box-shadow: 0 6px 20px rgba(42, 100, 232, 0.4);
                }
                .link-backup {
                    background: #f8f9ff;
                    padding: 20px;
                    border-radius: 8px;
                    margin: 25px 0;
                    border: 1px solid #e8eeff;
                }
                .link-backup p {
                    font-size: 14px;
                    color: #666666;
                    margin-bottom: 10px;
                }
                .link-text {
                    word-break: break-all;
                    font-family: monospace;
                    font-size: 12px;
                    color: #2A64E8;
                    background: white;
                    padding: 12px;
                    border-radius: 4px;
                    border: 1px solid #e8eeff;
                }
                .security-notice {
                    background: #fff0f7;
                    border-left: 4px solid #FF3A99;
                    padding: 20px;
                    border-radius: 8px;
                    margin: 25px 0;
                }
                .security-notice h3 {
                    color: #FF3A99;
                    margin-bottom: 10px;
                    font-size: 16px;
                }
                .security-notice ul {
                    padding-left: 20px;
                    color: #666666;
                }
                .security-notice li {
                    margin-bottom: 8px;
                }
                .footer {
                    text-align: center;
                    padding: 30px;
                    background: #f8f9ff;
                    color: #666666;
                    font-size: 12px;
                    border-top: 1px solid #e8eeff;
                }
                .brand {
                    color: #FF3A99;
                    font-weight: bold;
                }
                @media (max-width: 600px) {
                    .content {
                        padding: 30px 20px;
                    }
                    .header {
                        padding: 30px 20px;
                    }
                    .action-button {
                        display: block;
                        margin: 20px 0;
                    }
                }
            </style>
        </head>
        <body>
            <div class="container">
                <div class="header">
                    <h1>Восстановление пароля 🔐</h1>
                    <p>Open25 - Безопасность прежде всего</p>
                </div>
                
                <div class="content">
                    <div class="message">
                        <p>Здравствуйте!</p>
                        <p>Мы получили запрос на восстановление пароля для вашего аккаунта.</p>
                    </div>
                    
                    <div class="action-section">
                        <a href="%s" class="action-button">Восстановить пароль</a>
                    </div>
                    
                    <div class="link-backup">
                        <p><strong>Если кнопка не работает</strong>, скопируйте и вставьте в браузер следующую ссылку:</p>
                        <div class="link-text">%s</div>
                    </div>
                    
                    <div class="security-notice">
                        <h3>⚠️ Важно знать:</h3>
                        <ul>
                            <li>Ссылка действительна в течение 1 часа</li>
                            <li>Никому не передавайте эту ссылку</li>
                            <li>Если вы не запрашивали восстановление пароля, проигнорируйте это письмо</li>
                            <li>Для безопасности рекомендуем использовать надежный пароль</li>
                        </ul>
                    </div>
                </div>
                
                <div class="footer">
                    <p>Это письмо отправлено автоматически. Пожалуйста, не отвечайте на него.</p>
                    <p>&copy; 2024 <span class="brand">Open25</span>. Все права защищены.</p>
                </div>
            </div>
        </body>
        </html>
        """.formatted(resetLink, resetLink);
    }
}