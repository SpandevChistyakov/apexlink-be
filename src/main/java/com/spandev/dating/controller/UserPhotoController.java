package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.PhotoDescriptionDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.UserPhotoService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/photos")
@RequiredArgsConstructor
public class UserPhotoController {

    private final UserPhotoService userPhotoService;

    @RequireAppUser
    @PutMapping("/{userUuid}/{photoId}")
    @Operation(description = "Изменение главного фото пользователя")
    public ResponseEntity<Void> setMainPhoto(
            @PathVariable UUID userUuid,
            @PathVariable Long photoId,
            @AuthenticationPrincipal User currentUser) {

        userPhotoService.setMainPhoto(userUuid, currentUser, photoId);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userUuid}/{photoId}")
    @Operation(description = "Удалить фото пользователя")
    public ResponseEntity<Void> deletePhoto(
            @PathVariable UUID userUuid,
            @PathVariable Long photoId,
            @AuthenticationPrincipal User currentUser) {

        userPhotoService.deletePhoto(userUuid, currentUser, photoId);

        return ResponseEntity.noContent().build();
    }

    @RequireAppUser
    @PutMapping("/description")
    @Operation(description = "Редактировать описание фото пользователя")
    public ResponseEntity<ServerResponse<PhotoDescriptionDto>> updatePhotoDescription(
            @RequestBody PhotoDescriptionDto descriptionDto,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<PhotoDescriptionDto> res = userPhotoService.updatePhotoDescription(currentUser, descriptionDto);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }
}