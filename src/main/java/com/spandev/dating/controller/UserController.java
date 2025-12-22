package com.spandev.dating.controller;

import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.PersonalDataDto;
import com.spandev.dating.dto.user.ProfileFieldDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.helper.add_users.AddUsers;
import com.spandev.dating.service.iface.PortraitService;
import com.spandev.dating.service.iface.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    private final PortraitService portraitService;

    private final AddUsers addUsersService;

    @GetMapping("/profileData/{uuid}")
    @Operation(description = "Получить данные пользователя")
    public ResponseEntity<ServerResponse<UserProfileDto>> getUser(@PathVariable String uuid, Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();
        log.info("Иду за пользователем {}", currentUser.getUuidId());

        return userService.buildUserProfileDto(UUID.fromString(uuid), currentUser);

    }

    @PutMapping("/personalData")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<UserProfileDto>> updatePersonalData(@RequestBody PersonalDataDto dto, Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        ServerResponse<UserProfileDto> response = userService.updatePersonalData(dto, currentUser);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/field")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<UserProfileDto>> updateProfileField(@RequestBody ProfileFieldDto data, Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        ServerResponse<UserProfileDto> res = userService.updateUserData(data, currentUser);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PutMapping("/mainData")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<UserProfileDto>> updateMainData(@RequestBody UserProfileDto dto, Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        ServerResponse<UserProfileDto> res = userService.updateMainData(dto, currentUser);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PutMapping("/profileStatus")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<Void>> updateUserProfileStatus(@RequestBody String status, Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        ServerResponse<Void> response = userService.updateUserProfileStatus(status, currentUser);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/portrait/{userUuid}")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<PortraitDto>> updPortrait(
            @PathVariable UUID userUuid,
            @RequestBody PortraitDto portraitDto,
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();

        ServerResponse<PortraitDto> res = portraitService.updPortrait(userUuid, portraitDto, currentUser);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PostMapping("/{cnt}/{city}")
    @Operation(description = "")
    public ResponseEntity<Void> addUsers(@PathVariable Long cnt, @PathVariable Long city) {

        addUsersService.add(cnt, city);

        return new ResponseEntity<>(HttpStatus.OK);
    }
}
