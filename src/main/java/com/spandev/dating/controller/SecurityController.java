package com.spandev.dating.controller;

import com.spandev.dating.dto.security.PasswordRestoreDto;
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

    @PostMapping(value = "/restorePass", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> restorePass(@RequestBody RestorePassDto restorePassDto) {

        HttpStatus restorePass = passwordService.restorePass(restorePassDto);

        return new ResponseEntity<>(restorePass);
    }

    @DeleteMapping(value = "/restorePass", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> delFromRestorePass(@RequestBody RestorePassDto restorePassDto) {

        HttpStatus restorePass = passwordService.delFromRestorePass(restorePassDto);

        return new ResponseEntity<>(restorePass);
    }

    @PostMapping(value = "/confirmRestore", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> confirmRestore(@RequestBody PasswordRestoreDto restoreDto) {

        HttpStatus restorePass = passwordService.updatePass(restoreDto);

        return new ResponseEntity<>(restorePass);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<String> handleException(Exception e) {

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("ОШИБКА! Не могу сохранить данные");
    }
}
