package com.spandev.dating.controller;

import com.spandev.dating.service.impl.PromoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/promo")
@RequiredArgsConstructor
public class SubscribeController {

    private final PromoService promoService;

    @PostMapping("/subscribe")
    public ResponseEntity<Void> subscribe(@RequestBody SubscribeRequest request) {

        if (request.email() == null || !request.email().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return ResponseEntity.badRequest().build();
        }

        try {
            promoService.subscribe(request.email());
        } catch (Exception e) {
            log.error("Ошибка подписки", e);
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("/confirm-wishlist-email")
    public ResponseEntity<Void> confirm(@RequestParam UUID token) {

        boolean ok = promoService.confirm(token);

        if (!ok) {
            return ResponseEntity.status(404).build();
        }

        return ResponseEntity.status(302)
                .location(URI.create("https://apexlink.ru/confirmed"))
                .build();
    }

    @GetMapping("/total-in-list/{cityId}")
    public ResponseEntity<Long> getTotalInWishList(@PathVariable Long cityId) {

        try {

            Long totalInList = promoService.getTotalConfirmedInWishList(cityId);
            return ResponseEntity.ok(totalInList);
        } catch (Exception e) {

            return ResponseEntity.ok(0L);
        }
    }

    public record SubscribeRequest(String email, boolean pdAgree) {

    }
}
