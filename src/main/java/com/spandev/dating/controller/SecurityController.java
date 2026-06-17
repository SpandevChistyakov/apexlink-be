package com.spandev.dating.controller;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.ChangePassDto;
import com.spandev.dating.dto.security.RestorePassDto;
import com.spandev.dating.dto.security.RestorePasswordToken;
import com.spandev.dating.entity.User;
import com.spandev.dating.securityservice.iface.ChangePasswordService;
import com.spandev.dating.securityservice.iface.PasswordService;
import com.spandev.dating.service.iface.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping("/api/secure")
@RequiredArgsConstructor
public class SecurityController {

    private final PasswordService passwordService;

    private final ChangePasswordService changePasswordService;

    @PostMapping(value = "/restorePasswordQuery", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<ServerResponse<Void>> restorePass(@RequestBody RestorePassDto restorePassDto) {

        ServerResponse<Void> response = passwordService.handleRestorePassQuery(restorePassDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping(value = "/changePassRequest", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<ServerResponse<Void>> changePassRequest(
            @RequestBody ChangePassDto changePassDto,
            @AuthenticationPrincipal User currentuser) {

        ServerResponse<Void> response = changePasswordService.handleChangePasswordRequest(currentuser, changePassDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping(value = "/changePassword", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<ServerResponse<Void>> changePassword(@RequestBody ChangePassDto changePassDto) {

        ServerResponse<Void> response = changePasswordService.handleChangePassword(changePassDto);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(value = "/validateRestorePasswordToken")
    public ResponseEntity<ServerResponse<Void>> validateRestorePasswordToken(@RequestBody RestorePasswordToken dto) {

        ServerResponse<Void> response = passwordService.validateRestorePasswordToken(dto.getToken());

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(value = "/restorePassword", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<ServerResponse<Void>> restorePassword(@RequestBody ChangePassDto changePassDto) {

        ServerResponse<Void> response = passwordService.changePassword(changePassDto);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
