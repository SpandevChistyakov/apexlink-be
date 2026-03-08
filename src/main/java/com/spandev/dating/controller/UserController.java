package com.spandev.dating.controller;

import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.*;
import com.spandev.dating.entity.User;
import com.spandev.dating.helper.add_users.AddUsers;
import com.spandev.dating.service.iface.PortraitService;
import com.spandev.dating.service.iface.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    private final PortraitService portraitService;

    private final AddUsers addUsersService;

    @GetMapping("/profileData/{uuid}")
    @Operation(description = "Получить данные пользователя")
    public ResponseEntity<ServerResponse<UserProfileDto>> getUser(
            @PathVariable String uuid,
            @AuthenticationPrincipal User currentUser) {

        log.info("Иду за пользователем {}", currentUser.getUuidId());

        return userService.buildUserProfileDto(UUID.fromString(uuid), currentUser);

    }

    @PutMapping("/personalData")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<UserProfileDto>> updatePersonalData(
            @RequestBody PersonalDataDto dto,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<UserProfileDto> response = userService.updatePersonalData(dto, currentUser);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/field")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<UserProfileDto>> updateProfileField(
            @RequestBody ProfileFieldDto data,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<UserProfileDto> res = userService.updateUserData(data, currentUser);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PutMapping("/mainData")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<UserProfileDto>> updateMainData(
            @RequestBody UserProfileDto dto,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<UserProfileDto> res = userService.updateMainData(dto, currentUser);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PutMapping("/readinessStatus")
    @Operation(description = "")
    public ResponseEntity<Void> updateUserProfileStatus(
            @RequestBody List<Integer> statuses,
            @AuthenticationPrincipal User currentUser) {

        userService.updateUserProfileStatus(statuses, currentUser);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/portrait/{userUuid}")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<PortraitDto>> updPortrait(
            @PathVariable UUID userUuid,
            @RequestBody PortraitDto portraitDto,
            @AuthenticationPrincipal User currentUser) {

        ServerResponse<PortraitDto> res = portraitService.updPortrait(userUuid, portraitDto, currentUser);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PatchMapping("/profileVisibility")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<Void>> updProfileVisibility(
            @RequestBody ProfileVisibilitySettingsDto visibilitySettingsDto,
            @AuthenticationPrincipal User currentUser) {

        userService.updVisibilitySettings(currentUser, visibilitySettingsDto);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/notificationPolicies")
    @Operation(description = "Обновление политик уведомлений пользователя о событиях")
    public ResponseEntity<ServerResponse<Void>> updNotificationPolicies(
            @RequestBody NotificationPoliciesDto notificationPoliciesDto,
            @AuthenticationPrincipal User currentUser) {

        userService.updNotificationPolicies(currentUser, notificationPoliciesDto);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/freeze")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<Void>> freezeAccount(
            @AuthenticationPrincipal User currentUser,
            @RequestBody String password) {

        ServerResponse<Void> response = userService.freeze(currentUser, password);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping
    @Operation(description = "")
    public ResponseEntity<ServerResponse<Void>> deleteAccount(
            @AuthenticationPrincipal User currentUser,
            @RequestBody String password) {

        ServerResponse<Void> response = userService.delete(currentUser, password);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/addTest/{cnt}/{city}")
    @Operation(description = "")
    public ResponseEntity<Void> addUsers(@PathVariable Long cnt, @PathVariable Long city) {

        addUsersService.add(cnt, city);

        return new ResponseEntity<>(HttpStatus.OK);
    }
}
