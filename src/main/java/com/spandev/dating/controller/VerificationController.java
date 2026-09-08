package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.user.VerificationStatusDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.VerificationPhotoService;
import com.spandev.dating.service.iface.VerificationStatusService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/verification")
@RequiredArgsConstructor
public class VerificationController {

    private final VerificationPhotoService fileService;

    private final VerificationStatusService verificationStatusService;

    @RequireAppUser
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(description = "Загрузка фото для верификации")
    public ResponseEntity<Void> uploadVerificationPhoto(
            @RequestParam("photo") MultipartFile photo,
            @AuthenticationPrincipal User currentUser) {

        fileService.uploadPhoto(photo, currentUser);
        return ResponseEntity.noContent().build();
    }

    @RequireAppUser
    @GetMapping("/verificationStatus")
    public ResponseEntity<VerificationStatusDto> getVerificationPhotoStatus(@AuthenticationPrincipal User currentUser) {

        VerificationStatusDto statusDto = verificationStatusService.getVerificationStatus(currentUser);
        return ResponseEntity.ok(statusDto);
    }
}
