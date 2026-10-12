package com.spandev.dating.service.util;

import com.spandev.dating.configuration.UnisenderProperties;
import com.spandev.dating.service.iface.EmailSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name="app.email.provider", havingValue="unisender", matchIfMissing=true)
public class UnisenderEmailSender implements EmailSender {

    private final RestTemplate restTemplate;

    private final UnisenderProperties properties;

    public void send(String to, String subject, String html, String from, String fromName) {

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("format", "json");
        params.add("api_key", properties.apiKey());
        params.add("email", to);
        params.add("sender_name", fromName);
        params.add("sender_email", from);
        params.add("subject", subject);
        params.add("body", html);
        params.add("list_id", String.valueOf(properties.listId()));
        params.add("error_checking", "1");
        params.add("lang", "ru");
        params.add("track_read", "1");
        params.add("track_links", "1");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        try {

            ResponseEntity<String> response = restTemplate.postForEntity(
                    properties.baseUrl() + "/sendEmail",
                    request,
                    String.class
            );

            if (!response.getStatusCode().is2xxSuccessful()) {

                log.error("Unisender HTTP error: status={}, body={}", response.getStatusCode(), response.getBody());
                throw new RuntimeException("Unisender send failed: " + response.getStatusCode());
            }

            String body = response.getBody();
            log.info("Unisender send OK: to={}, subject={}, response={}", to, subject, body);

            if (body != null && body.contains("\"errors\"")) {

                log.error("Unisender API error in response: {}", body);
                throw new RuntimeException("Unisender API error: " + body);
            }

        } catch (Exception e) {

            log.error("Failed to send email via Unisender: to={}, subject={}", to, subject, e);
            throw new RuntimeException("Не удалось отправить письмо через Unisender", e);
        }
    }

    public void sendFromNoreply(String to, String subject, String html) {

        send(to, subject, html, properties.senderNoreply(), properties.senderNoreplyName());
    }
}