package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.VideoUploadRequest;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.VideoFileService;
import com.spandev.dating.service.util.Status;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/video")
@RequiredArgsConstructor
public class VideoFileController {

    private final VideoFileService fileService;

    @RequireAppUser
    @PostMapping("/upload")
    @Operation(description = "Загрузка видео")
    public ResponseEntity<ServerResponse<Void>> uploadVideo(
            @Valid @ModelAttribute VideoUploadRequest request,
            BindingResult bindingResult,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Void> response;
        HttpStatus status = HttpStatus.OK;

        log.info("Загружается файл: {}", request.getUserVideo() != null ? request.getUserVideo().getOriginalFilename() : "null");

        if (bindingResult.hasErrors()) {

            log.error("Ошибки валидации: {}", bindingResult.getAllErrors());
            response = new ServerResponse<Void>().setStatus(Status.DATA_VALIDATION_ERROR);
            status = HttpStatus.BAD_REQUEST;
        } else {

            response = fileService.uploadVideo(request, currentUser);
        }

        return new ResponseEntity<>(response, status);
    }

    @RequireAppUser
    @DeleteMapping("/{fileName}")
    @Operation(description = "Удалить видео пользователя")
    public ResponseEntity<Void> deleteVideo(
            @PathVariable String fileName,
            @AuthenticationPrincipal User currentUser) {

        fileService.deleteVideo(currentUser, fileName);

        return ResponseEntity.noContent().build();
    }

}
