package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireSuperAdmin;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.impl.PromoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/admin/promo")
@RequiredArgsConstructor
public class AdminPromoController {

    private final PromoService promoService;

    @Value("${app.admin.secret}")
    private String adminSecret;

    @RequireSuperAdmin
    @PostMapping("/launch")
    public ResponseEntity<PromoService.LaunchResult> launch(
            @RequestHeader("X-Admin-Secret") String secret,
            @RequestBody LaunchRequest request,
            @AuthenticationPrincipal User currentUser) {

        if (!adminSecret.equals(secret)) {
            return ResponseEntity.status(403).build();
        }

        if (request.cityId() == null) {
            return ResponseEntity.badRequest().build();
        }

        PromoService.LaunchResult result = promoService.launchCity(request.cityId());
        return ResponseEntity.ok(result);
    }

    public record LaunchRequest(Long cityId) {

    }
}
