package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireVerifiedAppUser;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.like.LikeRequestDto;
import com.spandev.dating.dto.like.WSLikeStatsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.LikeService;
import com.spandev.dating.service.util.Status;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping
    @RequireVerifiedAppUser
    @Operation(
            summary = "Обработка Like/RevokeLike",
            description = "Эндпоинт для отправки Like/RevokeLike другому пользователю. " +
                    "Принимает UUID целевого пользователя и UUID текущего пользователя. " +
                    "В случае взаимного Like создается мэтч между пользователями."
    )
    public ResponseEntity<ServerResponse<Void>> processLike(
            @RequestBody LikeRequestDto requestDto,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<Void> response = new ServerResponse<Void>().setStatus(Status.SUCCESS);
        likeService.processLike(requestDto, currentUser);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping
    @Operation(
            summary = "Получение статистики лайков",
            description = "Возвращает статистику лайков для текущего пользователя: " +
                    "количество полученных лайков, отправленных лайков, " +
                    "количество взаимных симпатий (мэтчей)."
    )
    public ResponseEntity<ServerResponse<WSLikeStatsDto>> getLikeStats(@AuthenticationPrincipal User currentUser) {

        WSLikeStatsDto likeStats = likeService.getLikeStats(currentUser);
        ServerResponse<WSLikeStatsDto> response = new ServerResponse<WSLikeStatsDto>()
                .setPayload(likeStats)
                .setStatus(Status.SUCCESS);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}