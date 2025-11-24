package com.spandev.dating.controller;

import com.spandev.dating.dto.ConfirmRegDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.ReservedUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.iface.RegisterService;
import com.spandev.dating.service.iface.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping("/register")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegisterService registerService;

    private final UserService userService;

    @Operation(summary = "")
    @PostMapping(value = "/new", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> createUser(@RequestBody ConfirmRegDto confirmRegDto) {

        HttpStatus userCreated = registerService.createUser(confirmRegDto);

        return new ResponseEntity<>(userCreated);
    }

    @PostMapping(value = "/reserve", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<ServerResponse<Status>> reserveUser(@RequestBody UserRegDto userRegDto) {

        ServerResponse<Status> userReserved = registerService.reserveUser(userRegDto);

        return new ResponseEntity<>(userReserved, HttpStatus.OK);
    }

    @DeleteMapping(value = "/deleteReservedUser", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> deleteReservedUser(@RequestBody UserRegDto userRegDto) {

        HttpStatus userReserved = registerService.deleteReservedUser(userRegDto);

        return new ResponseEntity<>(userReserved);
    }

//    @GetMapping("/loginAvailable/{login}")
//    public ResponseEntity<Boolean> loginAvailable(@PathVariable String login) {
//
//        Optional<User> user = userService.findByLogin(login);
//
//        Optional<ReservedUser> reservedUser = registerService.findByReservedLogin(login);
//
//        Boolean loginAvailable = user.isEmpty() && reservedUser.isEmpty();
//
//        return new ResponseEntity<>(loginAvailable, HttpStatus.OK);
//    }

    @GetMapping("/emailAvailable/{email}")
    public ResponseEntity<Boolean> emailAvailable(@PathVariable String email) {

        Optional<User> user = registerService.findByEmail(email);

        Optional<ReservedUser> reservedUser = registerService.findByReservedEmail(email);

        Boolean emailAvailable = user.isEmpty() && reservedUser.isEmpty();

        return new ResponseEntity<>(emailAvailable, HttpStatus.OK);
    }
}
