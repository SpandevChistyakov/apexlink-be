package com.spandev.dating.controller;

import com.spandev.dating.dto.security.CredentialsDto;
import com.spandev.dating.dto.security.TokenPairDto;
import com.spandev.dating.securityservice.iface.LoginService;
import com.spandev.dating.securityservice.iface.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.spandev.dating.constant.Constants.BAD_CREDENTIALS;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    @Value("${ttl.token.refresh}")
    private Integer ttlRefreshToken;

    private final TokenService tokenService;

    private final LoginService loginService;

    @PostMapping("/refresh")
    public ResponseEntity<TokenPairDto> refreshToken(
            @RequestBody String login,
            @CookieValue(name = "refreshToken", required = false) String refreshToken) {

        TokenPairDto tokenPairDto = tokenService.refreshToken(login, refreshToken);

        ResponseCookie cookie = getCookie(tokenPairDto);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(tokenPairDto);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenPairDto> login(@RequestBody CredentialsDto credentialsDto) {

        TokenPairDto tokenPairDto = loginService.login(credentialsDto);

        if (tokenPairDto.getErrorMessage() != null && tokenPairDto.getErrorMessage().equals(BAD_CREDENTIALS)) {

            tokenPairDto
                    .setRefreshToken(null)
                    .setAccessToken(null);
            return new ResponseEntity<>(tokenPairDto, HttpStatus.OK);
        }

        ResponseCookie cookie = getCookie(tokenPairDto);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(tokenPairDto);
    }

    private ResponseCookie getCookie(TokenPairDto tokenPairDto) {

        return ResponseCookie.from("refreshToken", tokenPairDto.getRefreshToken())
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(ttlRefreshToken)
                .sameSite("None")
                .build();
    }
}
