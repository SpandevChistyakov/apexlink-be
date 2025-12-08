package com.spandev.dating.controller;

import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.dto.security.CredentialsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.securityservice.iface.LoginService;
import com.spandev.dating.securityservice.iface.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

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
    public ResponseEntity<AuthResponse> refreshToken(@CookieValue(name = "refreshToken", required = false) String refreshToken) {

        AuthResponse tokenPairDto = tokenService.refreshToken(refreshToken);

        ResponseCookie cookie = getCookie(tokenPairDto.getRefreshToken(), ttlRefreshToken);
        tokenPairDto.setRefreshToken(null);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(tokenPairDto);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody CredentialsDto credentialsDto) {

        AuthResponse tokenPairDto = loginService.login(credentialsDto);

        if (tokenPairDto.getErrorMessage() != null && tokenPairDto.getErrorMessage().equals(BAD_CREDENTIALS)) {

            tokenPairDto
                    .setRefreshToken(null)
                    .setAccessToken(null);
            return new ResponseEntity<>(tokenPairDto, HttpStatus.OK);
        }

        ResponseCookie cookie = getCookie(tokenPairDto.getRefreshToken(), ttlRefreshToken);
        tokenPairDto.setRefreshToken(null);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(tokenPairDto);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(Principal principal) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null ||
                    !authentication.isAuthenticated() ||
                    authentication.getPrincipal() == null ||
                    !(authentication.getPrincipal() instanceof User)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            User user = (User) authentication.getPrincipal();
            Long userId = user.getId();

            loginService.deleteRefreshToken(userId);

            SecurityContextHolder.clearContext();

            ResponseCookie cookie = getCookie("", 0);

            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();

        } catch (Exception e) {
            log.error("Error during logout", e);
            // Все равно возвращаем успех и очищаем куки
            ResponseCookie cookie = getCookie("", 0);
            SecurityContextHolder.clearContext();

            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
        }
    }

    private ResponseCookie getCookie(String refreshToken, Integer ttl) {

        return ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(ttl)
                .sameSite("None")
                .build();
    }

}
