package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireActiveVerifiedAppUser;
import com.spandev.dating.annotation.RequireVerifiedAppUser;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.favorite.FavoriteRequestDto;
import com.spandev.dating.dto.favorite.FavoriteResponseDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.FavoriteService;
import com.spandev.dating.service.util.Status;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping
    @RequireActiveVerifiedAppUser
    @Operation(
            summary = "Добавление в избранное / удаление из избранного",
            description = "Эндпоинт для обработки операций с избранным. " +
                    "Принимает UUID целевого пользователя и UUID текущего пользователя"
    )
    public ResponseEntity<ServerResponse<FavoriteResponseDto>> processFavorite(
            @RequestBody FavoriteRequestDto requestDto,
            @AuthenticationPrincipal User currentUser) {

        FavoriteResponseDto res = favoriteService.processFavorite(requestDto, currentUser);
        ServerResponse<FavoriteResponseDto> response = new ServerResponse<FavoriteResponseDto>()
                .setPayload(res)
                .setStatus(Status.SUCCESS);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}