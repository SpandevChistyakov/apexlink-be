package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireSuperAdmin;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.impl.PromoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/admin/promo")
@RequiredArgsConstructor
public class AdminPromoController {

    private final PromoService promoService;

    @RequireSuperAdmin
    @PostMapping("/launch")
    public ResponseEntity<PromoService.LaunchResult> launch(
            @RequestBody LaunchRequest request,
            @AuthenticationPrincipal User currentUser) {

        if (request.cityId() == null) {
            return ResponseEntity.badRequest().build();
        }

        PromoService.LaunchResult result = promoService.launchCity(request.cityId());
        return ResponseEntity.ok(result);
    }

    public record LaunchRequest(Long cityId) {

    }
}
