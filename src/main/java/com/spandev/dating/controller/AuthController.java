package com.spandev.dating.controller;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.security.AuthResponse;
import com.spandev.dating.dto.security.CredentialsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.securityservice.iface.LoginService;
import com.spandev.dating.securityservice.iface.TokenService;
import com.spandev.dating.service.Status;
import jakarta.servlet.http.HttpServletRequest;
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

import static com.spandev.dating.constant.Constants.BAD_CREDENTIALS;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    @Value("${app.security.jwt.refresh-token-ttl}")
    private Integer ttlRefreshToken;

    private final TokenService tokenService;

    private final LoginService loginService;

    @PostMapping("/refresh")
    public ResponseEntity<ServerResponse<AuthResponse>> refreshToken(@CookieValue(name = "refreshToken", required = false) String refreshToken) {

        log.info("refreshToken: {}", refreshToken);
        AuthResponse tokenPairDto = tokenService.refreshToken(refreshToken);
        ServerResponse<AuthResponse> response = new ServerResponse<AuthResponse>().setPayload(tokenPairDto).setStatus(Status.SUCCESS);

        ResponseCookie cookie = getCookie(tokenPairDto.getRefreshToken(), ttlRefreshToken);
        tokenPairDto.setRefreshToken(null);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ServerResponse<AuthResponse>> login(@RequestBody CredentialsDto credentialsDto, HttpServletRequest httpRequest) {

//        String ip = getClientIp(httpRequest);
        AuthResponse tokenPairDto = loginService.login(credentialsDto);
        ServerResponse<AuthResponse> response = new ServerResponse<AuthResponse>().setPayload(tokenPairDto).setStatus(Status.SUCCESS);

        if (tokenPairDto.getErrorMessage() != null && tokenPairDto.getErrorMessage().equals(BAD_CREDENTIALS)) {

            tokenPairDto
                    .setRefreshToken(null)
                    .setAccessToken(null);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }

        ResponseCookie cookie = getCookie(tokenPairDto.getRefreshToken(), ttlRefreshToken);
        tokenPairDto.setRefreshToken(null);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }

//    private String getClientIp(HttpServletRequest request) {
//        String ip = request.getHeader("X-Forwarded-For");
//
//        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
//            ip = request.getHeader("Proxy-Client-IP");
//        }
//        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
//            ip = request.getHeader("WL-Proxy-Client-IP");
//        }
//        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
//            ip = request.getHeader("HTTP_CLIENT_IP");
//        }
//        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
//            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
//        }
//        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
//            ip = request.getRemoteAddr();
//        }
//
//        // Если несколько IP через запятую (цепочка прокси), берем первый
//        if (ip != null && ip.contains(",")) {
//            ip = ip.split(",")[0].trim();
//        }
//
//        return ip;
//    }

    @PostMapping("/logout")
    public ResponseEntity<ServerResponse<Void>> logout(Authentication authentication) {

        try {

            User user = (User) authentication.getPrincipal();
            Long userId = user.getId();

            loginService.deleteRefreshToken(userId);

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
                .secure(true)
                .path("/")
                .maxAge(ttl)
                .sameSite("None")
                .build();
    }

}
