package com.spandev.dating.exception;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.service.util.Status;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public abstract class BaseExceptionHandler {

    protected ResponseEntity<ServerResponse<Void>> buildResponse(Status status, HttpStatus httpStatus) {

        return new ResponseEntity<>(
                new ServerResponse<Void>().setStatus(status),
                httpStatus
        );
    }
}
