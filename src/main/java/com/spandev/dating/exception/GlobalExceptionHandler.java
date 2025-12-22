//package com.spandev.dating.exception;
//
//import com.spandev.dating.dto.ServerResponse;
//import com.spandev.dating.service.Status;
//import jakarta.validation.ConstraintViolationException;
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.dao.DataIntegrityViolationException;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.transaction.TransactionSystemException;
//import org.springframework.validation.FieldError;
//import org.springframework.web.bind.MethodArgumentNotValidException;
//import org.springframework.web.bind.annotation.ControllerAdvice;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.ResponseStatus;
//import org.springframework.web.multipart.MaxUploadSizeExceededException;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@ControllerAdvice
//@Slf4j
//public class GlobalExceptionHandler {
//
////    @ExceptionHandler(Exception.class)
////    public ResponseEntity<String> handleAllExceptions(Exception e) {
////
////        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
////                .body("Server error occurred");
////    }
//
//    @ExceptionHandler(TransactionSystemException.class)
//    public ResponseEntity<ErrorResponse> handleTransactionException(TransactionSystemException ex) {
//
//        log.error("❌ Transaction failed: ", ex);
//
//        // Получите root cause
//        Throwable rootCause = ex.getRootCause();
//        if (rootCause != null) {
//            log.error("❌ Root cause: ", rootCause);
//
//            if (rootCause instanceof ConstraintViolationException) {
//                ConstraintViolationException constraintEx = (ConstraintViolationException) rootCause;
//                for (var violation : constraintEx.getConstraintViolations()) {
//                    log.error("❌ Constraint violation: {} - {}",
//                            violation.getPropertyPath(), violation.getMessage());
//                }
//            }
//        }
//
//        ErrorResponse errorResponse = new ErrorResponse(
//                HttpStatus.INTERNAL_SERVER_ERROR.value(),
//                "Transaction failed",
//                "Database constraint violation"
//        );
//        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//
//    @ExceptionHandler(DataIntegrityViolationException.class)
//    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
//
//        log.error("❌ Data integrity violation: ", ex);
//
//        ErrorResponse errorResponse = new ErrorResponse(
//                HttpStatus.INTERNAL_SERVER_ERROR.value(),
//                "Data integrity violation",
//                ex.getMostSpecificCause().getMessage()
//        );
//        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<ErrorResponse> handleAllExceptions(Exception ex) {
//
//        log.error("❌ Global exception: ", ex);
//
//        ErrorResponse errorResponse = new ErrorResponse(
//                HttpStatus.INTERNAL_SERVER_ERROR.value(),
//                "Internal server error",
//                ex.getMessage()
//        );
//        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
//    }
//
//    @Data
//    @AllArgsConstructor
//    public static class ErrorResponse {
//
//        private int status;
//
//        private String error;
//
//        private String message;
//    }
//
//    @ExceptionHandler(MaxUploadSizeExceededException.class)
//    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
//    public ServerResponse<Void> handleMaxSizeException(MaxUploadSizeExceededException ex) {
//
//        log.error("Файл слишком большой: {}", ex.getMessage());
//        return new ServerResponse<Void>().setStatus(Status.FILE_DESCRIPTION_ERROR);
//    }
//
//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    @ResponseStatus(HttpStatus.BAD_REQUEST)
//    public ServerResponse<Map<String, String>> handleValidationExceptions(
//            MethodArgumentNotValidException ex) {
//
//        Map<String, String> errors = new HashMap<>();
//        ex.getBindingResult().getAllErrors().forEach((error) -> {
//            String fieldName = ((FieldError) error).getField();
//            String errorMessage = error.getDefaultMessage();
//            errors.put(fieldName, errorMessage);
//        });
//
//        log.error("Ошибки валидации: {}", errors);
//
//        ServerResponse<Map<String, String>> response = new ServerResponse<>();
//        response.setStatus(Status.DATA_VALIDATION_ERROR);
//        response.setPayload(errors);
//        return response;
//    }
//
//}
