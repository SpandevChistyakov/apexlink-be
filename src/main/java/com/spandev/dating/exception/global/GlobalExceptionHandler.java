package com.spandev.dating.exception.global;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.service.util.Status;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;


@Slf4j
@Order(10000)
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TransactionSystemException.class)
    public ResponseEntity<ServerResponse<Void>> handleTransactionException(TransactionSystemException ex) {

        log.error("Transaction failed: ", ex);

        // root cause
        Throwable rootCause = ex.getRootCause();
        if (rootCause != null) {
            log.error("Root cause: ", rootCause);

            if (rootCause instanceof ConstraintViolationException) {
                ConstraintViolationException constraintEx = (ConstraintViolationException) rootCause;
                for (var violation : constraintEx.getConstraintViolations()) {
                    log.error("Constraint violation: {} - {}",
                            violation.getPropertyPath(), violation.getMessage());
                }
            }
        }

        log.error("Transaction failed: {}", ex.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>().setStatus(Status.INTERNAL_SERVER_ERROR);

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ServerResponse<Void>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {

        log.error("Data integrity violation: {}", ex.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>().setStatus(Status.INTERNAL_SERVER_ERROR);

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ServerResponse<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.error("Ошибки валидации: {}", errors);

        ServerResponse<Map<String, String>> response = new ServerResponse<>();
        response.setStatus(Status.DATA_VALIDATION_ERROR);
        response.setPayload(errors);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ServerResponse<Void>> handleGeneralException(Exception e) {

        log.error("Unexpected error: {}", e.getMessage(), e);
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.INTERNAL_SERVER_ERROR);
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
