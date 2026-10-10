package com.spandev.dating.service.impl;

import com.spandev.dating.entity.Promo;
import com.spandev.dating.exception.email.EmailAlreadyInUseException;
import com.spandev.dating.repository.EmailAvailabilityRepository;
import com.spandev.dating.repository.PromoRepository;
import com.spandev.dating.service.util.DataEncryptionService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.UnisenderClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromoService {

    private final PromoRepository promoRepository;

    private final HmacUtil hmacUtil;

    private final DataEncryptionService encryptionService;

    private final EmailAvailabilityRepository emailAvailabilityRepository;

    private final UnisenderClient unisenderClient;

    private final ResourceLoader resourceLoader;

    @Value("${app.waitlist.default-city-id}")
    private Long defaultCityId;

    @Value("${server.host}")
    private String host;

    @Value("${server.http-scheme}")
    private String httpScheme;

    @Transactional(readOnly = true)
    public Long getTotalConfirmedInWishList(Long cityId) {

        return promoRepository.countByCityIdAndConfirmedAtIsNotNull(cityId);
    }

    @Transactional
    public void subscribe(String email) {

        String normalized = email.trim().toLowerCase();
        String hash = hmacUtil.hmacForEmail(normalized);

        if (promoRepository.existsByEmailHash(hash) || emailAvailabilityRepository.isEmailInUse(hash)) {
            log.info("Email занят или уже в списке");
            throw new EmailAlreadyInUseException();
        }

        byte[] iv = encryptionService.generateIv();
        byte[] encrypted = encryptionService.encrypt(normalized, iv);

        Promo promo = new Promo()
                .setCityId(defaultCityId)
                .setEmailEncrypted(encrypted)
                .setEmailIv(iv)
                .setEmailHash(hash);

        promo = promoRepository.save(promo);

        String confirmLink = httpScheme + "://" + host + "/api/promo/confirm-wishlist-email?token=" + promo.getConfirmToken();
        String html = loadTemplate("waitlist-confirm.html")
                .replace("{{confirmLink}}", confirmLink);

        unisenderClient.sendFromNoreply(normalized, "Подтверди подписку на ApexLink", html);

        log.info("Подписка создана: {}", normalized);
    }

    @Transactional
    public boolean confirm(UUID token) {

        return promoRepository.findByConfirmToken(token)
                .map(promo -> {
                    if (promo.getConfirmedAt() == null) {
                        promo.setConfirmedAt(Instant.now());
                        log.info("Подтверждено: id={}", promo.getId());
                    }
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public LaunchResult launchCity(Long cityId) {

        List<Promo> ready = promoRepository.findReadyToInvite(cityId);
        int sent = 0;
        int failed = 0;

        for (Promo promo : ready) {
            try {
                String email = encryptionService.decrypt(promo.getEmailEncrypted(), promo.getEmailIv());
                String inviteLink = httpScheme + "://" + host + "/registration";
                String html = loadTemplate("waitlist-invite.html")
                        .replace("{{inviteLink}}", inviteLink);

                unisenderClient.sendFromNoreply(email, "ApexLink открывается", html);
                promo.setInvitedAt(Instant.now());
                sent++;
            } catch (Exception e) {
                log.error("Ошибка отправки: promo id={}", promo.getId(), e);
                failed++;
            }
        }

        promoRepository.saveAll(ready);
        log.info("Рассылка по городу {}: отправлено={}, ошибок={}", cityId, sent, failed);

        return new LaunchResult(sent, failed, ready.size());
    }

    private String loadTemplate(String name) {

        try {
            Resource resource = resourceLoader.getResource("classpath:templates/email/" + name);
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Не могу загрузить шаблон: " + name, e);
        }
    }

    public record LaunchResult(int sent, int failed, int total) {

    }
}
