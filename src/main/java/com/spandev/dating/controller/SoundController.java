package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.GlobalSoundSettingsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.messages.MuteInterval;
import com.spandev.dating.service.iface.SoundService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@Validated
@RequestMapping("/api/sounds")
@RequiredArgsConstructor
public class SoundController {

    private final SoundService soundService;

    @GetMapping("/global")
    @RequireAppUser
    @Operation(summary = "Получить глобальные настройки звука", description = "Получить глобальные настройки звука")
    public ResponseEntity<GlobalSoundSettingsDto> sendMessage(@AuthenticationPrincipal User currentUser) {

        log.debug("About to get global sound settings. User UUID: {}", currentUser.getUuidId());
        GlobalSoundSettingsDto settings = soundService.getGlobalSoundSettings(currentUser);
        return ResponseEntity.ok(settings);
    }

    @RequireAppUser
    @GetMapping("/muteIntervals")
    @Operation(description = "Получить список интервалов выключения звука в конкретном чате")
    public ResponseEntity<List<MuteInterval.MuteIntervalDto>> getMessageComplaintCategories(
            @AuthenticationPrincipal User currentUser) {

        List<MuteInterval.MuteIntervalDto> payload = MuteInterval.INTERVALS;

        return ResponseEntity.ok(payload);
    }
}