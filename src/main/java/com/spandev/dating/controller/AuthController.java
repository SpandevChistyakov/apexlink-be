package com.spandev.dating.controller;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.dto.security.CredentialsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.securityservice.iface.LoginService;
import com.spandev.dating.securityservice.iface.TokenService;
import com.spandev.dating.service.util.Status;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final TokenService tokenService;

    private final LoginService loginService;

    @Value("${app.security.jwt.refresh-token-ttl}")
    private Integer ttlRefreshToken;

    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    @Value("${app.cookie.same-site:Lax}")
    private String cookieSameSite;

    @PostMapping("/refresh")
    public ResponseEntity<ServerResponse<AuthResponse>> refreshToken(
            @CookieValue(name = "refreshToken", required = false) String refreshToken,
            HttpServletRequest httpRequest) {

        AuthResponse tokenPairDto = tokenService.refreshToken(refreshToken, httpRequest);
        ServerResponse<AuthResponse> response = new ServerResponse<AuthResponse>().setPayload(tokenPairDto).setStatus(Status.SUCCESS);

        if (tokenPairDto.getRefreshToken() != null) {

            ResponseCookie cookie = getCookie(tokenPairDto.getRefreshToken(), ttlRefreshToken);
            tokenPairDto.setRefreshToken(null);

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(response);
        }

        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ServerResponse<AuthResponse>> login(@RequestBody CredentialsDto credentialsDto, HttpServletRequest httpRequest) {

        ServerResponse<AuthResponse> response = loginService.login(credentialsDto, httpRequest);

        AuthResponse auth = response.getPayload();
        ResponseCookie cookie = getCookie(auth.getRefreshToken(), ttlRefreshToken);
        auth.setRefreshToken(null);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<ServerResponse<Void>> logout(
            @CookieValue(name = "refreshToken") String refreshToken,
            @AuthenticationPrincipal User currentUser) {

        try {

            loginService.deleteRefreshToken(currentUser, refreshToken);

            SecurityContextHolder.clearContext();

            ResponseCookie cookie = getCookie("", 0);
            ServerResponse<Void> response = new ServerResponse<Void>().setStatus(Status.SUCCESS);

            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(response);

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
                .secure(cookieSecure)
                .path("/")
                .maxAge(ttl)
                .sameSite(cookieSameSite)
                .build();
    }

}
