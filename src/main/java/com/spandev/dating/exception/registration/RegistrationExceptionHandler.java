package com.spandev.dating.exception.registration;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.service.util.Status;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@Order(102)
@ControllerAdvice
public class RegistrationExceptionHandler {

    @ExceptionHandler(InvalidConfirmationCodeException.class)
    public ResponseEntity<ServerResponse<Void>> handleInvalidConfirmationCode(InvalidConfirmationCodeException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.INVALID_CONFIRMATION_CODE);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ReservationNotFoundException.class)
    public ResponseEntity<ServerResponse<Void>> handleReservationNotFound(ReservationNotFoundException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.RESERVED_USER_NOT_FOUND);
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(IncorrectConfirmationCodeException.class)
    public ResponseEntity<ServerResponse<Void>> handleIncorrectConfirmationCode(IncorrectConfirmationCodeException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.INCORRECT_CONFIRMATION_CODE);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(EmailRegistryEntryNotFoundException.class)
    public ResponseEntity<ServerResponse<Void>> handleEmailRegistryEntryNotFound(EmailRegistryEntryNotFoundException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.EMAIL_REGISTRY_NOT_FOUND);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ReservationExpiredException.class)
    public ResponseEntity<ServerResponse<Void>> handleEmailRegistryEntryNotFound(ReservationExpiredException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.RESERVATION_CONFIRMATION_CODE_EXPIRED);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DataValidationException.class)
    public ResponseEntity<ServerResponse<Void>> handleDataValidation(DataValidationException e) {

        log.warn(e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.DATA_VALIDATION_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
}
