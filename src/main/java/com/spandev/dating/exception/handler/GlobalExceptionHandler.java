package com.spandev.dating.exception.handler;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.exception.ActionNotAllowedException;
import com.spandev.dating.service.Status;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ActionNotAllowedException.class)
    public ResponseEntity<ServerResponse<Void>> handleActionNotAllowed(ActionNotAllowedException e) {

        log.warn("Action not allowed: {}", e.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>()
                .setStatus(Status.ACTION_NOT_ALLOWED_EXCEPTION);
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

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

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ServerResponse<Void>> handleMaxSizeException(MaxUploadSizeExceededException ex) {

        log.error("Файл слишком большой: {}", ex.getMessage());
        ServerResponse<Void> response = new ServerResponse<Void>().setStatus(Status.FILE_SIZE_EXCEEDED);

        return new ResponseEntity<>(response, HttpStatus.PAYLOAD_TOO_LARGE);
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
