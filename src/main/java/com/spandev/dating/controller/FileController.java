package com.spandev.dating.controller;

import com.spandev.dating.dto.FileUploadRequest;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.iface.FileService;
import com.spandev.dating.service.iface.UrlProviderService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    private final UrlProviderService urlProviderService;

    @PostMapping("/upload")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<Void>> uploadPic(
            @Valid @ModelAttribute FileUploadRequest request,
            BindingResult bindingResult,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Void> response;
        HttpStatus status = HttpStatus.OK;

//        User currentUser = (User) authentication.getPrincipal();

        log.info("Загружается файл: {}, описание: {}",
                request.getUserPic() != null ? request.getUserPic().getOriginalFilename() : "null",
                request.getDescription());

        if (bindingResult.hasErrors()) {

            log.error("Ошибки валидации: {}", bindingResult.getAllErrors());
            response = new ServerResponse<Void>().setStatus(Status.DATA_VALIDATION_ERROR);
            status = HttpStatus.BAD_REQUEST;
        } else {

            response = fileService.uploadFile(request, currentUser);
        }

        return new ResponseEntity<>(response, status);
    }

    @GetMapping("/url/{userUuid}/{breakPoint}")
    @Operation(description = "Получить ссылки на фото профиля - главную и миниатюры")
    public ResponseEntity<ServerResponse<UserPhotoUrl>> getUserPhotoUrls(
            @PathVariable UUID userUuid,
            @PathVariable String breakPoint,
            @AuthenticationPrincipal User currentUser) {

//        User currentUser = (User) authentication.getPrincipal();

        return urlProviderService.getUserPhotoUrls(userUuid, currentUser, breakPoint);
    }

    @GetMapping("/headerAvatarUrl")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<String>> getHeaderAvatarUrl(Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        return urlProviderService.getHeaderAvatarUrl(currentUser);
    }

//    @PostMapping("/gifts/{userId}")
//    public ResponseEntity<List<Gift>> fetchGifts(@PathVariable Long userId) {
//
//        HttpStatus status = fileService.uploadFile(file);
//
//        return new ResponseEntity<>(status);
//    }
}
