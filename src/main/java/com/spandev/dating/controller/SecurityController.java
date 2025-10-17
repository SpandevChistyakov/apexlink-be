package com.spandev.dating.controller;

import com.spandev.dating.dto.security.ChangePassDto;
import com.spandev.dating.dto.security.RestorePassDto;
import com.spandev.dating.securityservice.iface.PasswordService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping("/secure")
@RequiredArgsConstructor
public class SecurityController {

    private final PasswordService passwordService;

    @PostMapping(value = "/restorePassQuery", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> restorePass(@RequestBody RestorePassDto restorePassDto) {

        HttpStatus restorePass = passwordService.restorePass(restorePassDto);

        return new ResponseEntity<>(restorePass);
    }

    @GetMapping(value = "/validateResetPassToken", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> validateResetPassToken(@RequestParam String token) {

        HttpStatus restorePass = passwordService.validateResetPassToken(token);

        return new ResponseEntity<>(restorePass);
    }

    @PostMapping(value = "/changePassword", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> changePassword(@RequestBody ChangePassDto changePassDto) {

        HttpStatus passChanged = passwordService.changePassword(changePassDto);

        return new ResponseEntity<>(passChanged);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<String> handleException(Exception e) {

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("ОШИБКА! Не могу сохранить данные");
    }
}
