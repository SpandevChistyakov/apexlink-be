package com.spandev.dating.service.impl;

import com.spandev.dating.dto.staffUser.StaffUserDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    private final ResourceLoader resourceLoader;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${server.host}")
    private String host;

    @Value("${server.http-scheme}")
    private String httpScheme;

    @Override
    public void sendNewUserEmail(String to, String token, String pass) {

        try {
            String emailContent = loadEmailTemplate("welcome-email.html")
                    .replace("{{email}}", to)
                    .replace("{{password}}", pass)
                    .replace("{{token}}", token);

            sendEmail(to, "Добро пожаловать в ApexLink! Ваши учетные данные", emailContent);
            log.info("Письмо с учетными данными для нового пользователя отправлено на: {}", to);

        } catch (Exception e) {
            log.error("Ошибка отправки письма на: {}", to, e);
            throw new RuntimeException("Не удалось отправить письмо", e);
        }
    }

    @Override
    public void sendNewStaffUserEmail(StaffUserDto staffUserDto, String pass) {

        String email = staffUserDto.getEmail();
        try {
            String emailContent = loadEmailTemplate("welcome-staff-email.html")
                    .replace("{{email}}", email)
                    .replace("{{password}}", pass)
                    .replace("{{name}}", staffUserDto.getName())
                    .replace("{{role}}", staffUserDto.getRole());

            sendEmail(email, "Добро пожаловать в ApexLink! Ваши учетные данные", emailContent);
            log.info("Письмо с учетными данными для нового сотрудника отправлено на: {}", email);

        } catch (Exception e) {
            log.error("Ошибка отправки письма на: {}", email, e);
            throw new RuntimeException("Не удалось отправить письмо", e);
        }
    }

    @Override
    public void sendRestorePasswordEmail(String to, String token) {

        String resetLink = httpScheme + "://" + host + "/new-password?token=" + token;
        log.info("Ссылка для восстановления пароля: {}", resetLink);

        try {
            String emailContent = loadEmailTemplate("reset-password-email.html")
                    .replace("{{resetLink}}", resetLink);

            sendEmail(to, "Восстановление пароля - ApexLink", emailContent);
            log.info("Письмо для восстановления пароля отправлено на: {}", to);

        } catch (Exception e) {
            log.error("Ошибка отправки письма на: {}", to, e);
            throw new RuntimeException("Не удалось отправить письмо", e);
        }
    }

    @Override
    public void sendChangeEmailRequest(String to, String token) {

        try {
            String emailContent = loadEmailTemplate("change-email-request.html")
                    .replace("{{token}}", token);

            sendEmail(to, "Код подтверждения для нового email - ApexLink", emailContent);
            log.info("Письмо с кодом подтверждения для нового email отправлено на: {}", to);

        } catch (Exception e) {
            log.error("Ошибка отправки письма на: {}", to, e);
            throw new RuntimeException("Не удалось отправить письмо", e);
        }
    }

    @Override
    public void sendChangeEmailNotificationToOldMail(User user, String confirmToken, String cancelToken,
                                                     String newEmail, String oldEmail) {

        try {
            String confirmLink = httpScheme + "://" + host + "/change-email?token=" + confirmToken;
            String cancelLink = httpScheme + "://" + host + "/change-email?token=" + cancelToken;

            String emailContent = loadEmailTemplate("change-email-notification.html")
                    .replace("{{oldEmail}}", oldEmail)
                    .replace("{{newEmail}}", newEmail)
                    .replace("{{confirmLink}}", confirmLink)
                    .replace("{{cancelLink}}", cancelLink);

            sendEmail(oldEmail, "Запрос на смену email в ApexLink", emailContent);
            log.info("Письмо с уведомлением о смене email отправлено на старый адрес: {}", oldEmail);

        } catch (Exception e) {
            log.error("Ошибка отправки письма на старый email: {}", oldEmail, e);
            throw new RuntimeException("Не удалось отправить письмо с уведомлением", e);
        }
    }

    @Override
    public void sendChangePasswordInstruction(String to, String confirmToken, String cancelToken) {

        try {
            String confirmLink = httpScheme + "://" + host + "/change-password?token=" + confirmToken;
            String cancelLink = httpScheme + "://" + host + "/change-password?token=" + cancelToken;

            String emailContent = loadEmailTemplate("change-password-instructions.html")
                    .replace("{{confirmLink}}", confirmLink)
                    .replace("{{cancelLink}}", cancelLink);

            sendEmail(to, "Запрос на смену пароля в ApexLink", emailContent);
            log.info("Письмо с уведомлением о смене пароля отправлено на адрес: {}", to);

        } catch (Exception e) {
            log.error("Ошибка отправки письма на email: {}", to, e);
            throw new RuntimeException("Не удалось отправить письмо с уведомлением", e);
        }
    }

    private void sendEmail(String to, String subject, String htmlContent) throws jakarta.mail.MessagingException {

        var message = mailSender.createMimeMessage();
        var helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);

        mailSender.send(message);
    }

    private String loadEmailTemplate(String templateName) throws IOException {

        Resource resource = resourceLoader.getResource("classpath:templates/email/" + templateName);
        return resource.getContentAsString(StandardCharsets.UTF_8);
    }
}