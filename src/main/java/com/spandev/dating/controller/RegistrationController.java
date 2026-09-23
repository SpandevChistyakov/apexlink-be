package com.spandev.dating.controller;

import com.spandev.dating.dto.ConfirmRegDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.iface.EmailAvailabilityService;
import com.spandev.dating.service.iface.RegisterService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping("/register")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegisterService registerService;

    private final EmailAvailabilityService emailAvailabilityService;

    @Operation(summary = "")
    @PostMapping(value = "/new", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> createUser(@RequestBody ConfirmRegDto confirmRegDto) {

        HttpStatus userCreated = registerService.createUser(confirmRegDto);

        return new ResponseEntity<>(userCreated);
    }

    @PostMapping(value = "/reserve", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<ServerResponse<String>> reserveUser(@RequestBody UserRegDto userRegDto) {

        ServerResponse<String> userReserved = registerService.reserveUser(userRegDto);

        return new ResponseEntity<>(userReserved, HttpStatus.OK);
    }

    @DeleteMapping(value = "/deleteReservedUser", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteReservedUser(@RequestBody UserRegDto userRegDto) {

        HttpStatus userReserved = registerService.deleteReservedUser(userRegDto);

        return new ResponseEntity<>(userReserved);
    }

    @GetMapping("/emailAvailable/{email}")
    public ResponseEntity<ServerResponse<Void>> emailAvailable(@PathVariable String email) {

        ServerResponse<Void> response = emailAvailabilityService.emailAvailable(email);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
