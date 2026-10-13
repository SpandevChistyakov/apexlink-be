package com.spandev.dating.controller;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.photo.ConfirmUploadRequest;
import com.spandev.dating.dto.photo.PhotoStatusResponse;
import com.spandev.dating.dto.photo.PresignedUploadRequest;
import com.spandev.dating.dto.photo.PresignedUploadResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.PhotoUploadService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/photos")
@RequiredArgsConstructor
public class PhotoUploadController {

    private final PhotoUploadService photoUploadService;

    @PostMapping("/presigned")
    @Operation(description = "Создать presigned URL для прямой загрузки фото в S3")
    public ResponseEntity<ServerResponse<PresignedUploadResponse>> presigned(
            @Valid @RequestBody PresignedUploadRequest request,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<PresignedUploadResponse> response =
                photoUploadService.createPresignedUpload(request, currentUser);

        HttpStatus status = response.getStatus().getCode() == 200
                ? HttpStatus.OK : HttpStatus.BAD_REQUEST;

        return new ResponseEntity<>(response, status);
    }

    @PostMapping("/confirm")
    @Operation(description = "Подтвердить загрузку фото в S3")
    public ResponseEntity<ServerResponse<Void>> confirm(
            @Valid @RequestBody ConfirmUploadRequest request,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Void> response = photoUploadService.confirmUpload(request, currentUser);

        HttpStatus status = response.getStatus().getCode() == 200
                ? HttpStatus.OK : HttpStatus.BAD_REQUEST;

        return new ResponseEntity<>(response, status);
    }

    @GetMapping("/{photoId}/status")
    @Operation(description = "Статус обработки фото")
    public ResponseEntity<ServerResponse<PhotoStatusResponse>> status(
            @PathVariable Long photoId,
            @AuthenticationPrincipal User currentUser) {

        return new ResponseEntity<>(photoUploadService.getPhotoStatus(photoId, currentUser), HttpStatus.OK);
    }
}