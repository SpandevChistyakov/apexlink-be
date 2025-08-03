package com.spandev.dating.controller;

import com.spandev.dating.dto.ConfirmRegDto;
import com.spandev.dating.dto.UserDto;
import com.spandev.dating.dto.security.CredentialsDto;
import com.spandev.dating.dto.security.TokenPairDto;
import com.spandev.dating.entity.ReservedUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.securityservice.iface.LoginService;
import com.spandev.dating.securityservice.iface.TokenService;
import com.spandev.dating.service.iface.RegisterService;
import com.spandev.dating.service.iface.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

import static com.spandev.dating.constant.Constants.BAD_CREDENTIALS;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping("/register")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegisterService registerService;

    private final UserService userService;

    @PostMapping(value = "/new", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> createUser(@RequestBody ConfirmRegDto confirmRegDto) {

        HttpStatus userCreated = registerService.createUser(confirmRegDto);

        return new ResponseEntity<>(userCreated);
    }

    @PostMapping(value = "/reserve", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> reserveUser(@RequestBody UserDto userDto) {

        HttpStatus userReserved = registerService.reserveUser(userDto);

        return new ResponseEntity<>(userReserved);
    }

    @DeleteMapping(value = "/deleteReservedUser", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<HttpStatus> deleteReservedUser(@RequestBody UserDto userDto) {

        HttpStatus userReserved = registerService.deleteReservedUser(userDto);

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
