//package com.spandev.dating.controller;
//
//import com.spandev.dating.dto.security.AuthResponse;
//import com.spandev.dating.dto.security.CredentialsDto;
//import com.spandev.dating.securityservice.iface.LoginService;
//import com.spandev.dating.securityservice.iface.TokenService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseCookie;
//import org.springframework.http.ResponseEntity;
//import org.springframework.test.util.ReflectionTestUtils;
//
//import static com.spandev.dating.constant.Constants.BAD_CREDENTIALS;
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.when;
//
//@ExtendWith(MockitoExtension.class)
//class AuthControllerTest {
//
//    @Mock
//    private TokenService tokenService;
//
//    @Mock
//    private LoginService loginService;
//
//    @InjectMocks
//    private AuthController authController;
//
//    private AuthResponse validTokenPair;
//
//    private AuthResponse invalidCredentialsTokenPair;
//
//    private CredentialsDto validCredentials;
//
//    private CredentialsDto invalidCredentials;
//
//    @BeforeEach
//    void setUp() {
//        // Инициализация тестовых данных
//        validTokenPair = new AuthResponse()
//                .setAccessToken("valid-access-token")
//                .setRefreshToken("valid-refresh-token")
//                .setErrorMessage(null);
//
//        invalidCredentialsTokenPair = new AuthResponse()
//                .setAccessToken(null)
//                .setRefreshToken(null)
//                .setErrorMessage(BAD_CREDENTIALS);
//
//        validCredentials = new CredentialsDto("testuser", "validPassword123");
//        invalidCredentials = new CredentialsDto("testuser", "wrongPassword");
//
//        // Устанавливаем значение для ttlRefreshToken через рефлексию
//        ReflectionTestUtils.setField(authController, "ttlRefreshToken", 86400); // 24 часа
//    }
//
//    @Test
//    void refreshToken_Success() {
//        // Arrange
//        String login = "testuser";
//        String refreshToken = "valid-refresh-token";
//        when(tokenService.refreshToken(refreshToken)).thenReturn(validTokenPair);
//
//        // Act
//        ResponseEntity<AuthResponse> response = authController.refreshToken(refreshToken);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertEquals(validTokenPair.getAccessToken(), response.getBody().getAccessToken());
//        assertEquals(validTokenPair.getRefreshToken(), response.getBody().getRefreshToken());
//
//        // Проверяем наличие cookie в заголовках
//        HttpHeaders headers = response.getHeaders();
//        assertTrue(headers.containsKey(HttpHeaders.SET_COOKIE));
//        String cookieHeader = headers.getFirst(HttpHeaders.SET_COOKIE);
//        assertNotNull(cookieHeader);
//        assertTrue(cookieHeader.contains("refreshToken=valid-refresh-token"));
//        assertTrue(cookieHeader.contains("HttpOnly"));
//        assertTrue(cookieHeader.contains("Secure"));
//        assertTrue(cookieHeader.contains("SameSite=None"));
//        assertTrue(cookieHeader.contains("Max-Age=86400"));
//    }
//
//    @Test
//    void refreshToken_NoRefreshTokenCookie_ShouldWork() {
//        // Arrange
//        String login = "testuser";
//        when(tokenService.refreshToken(null)).thenReturn(validTokenPair);
//
//        // Act
//        ResponseEntity<AuthResponse> response = authController.refreshToken(null);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//    }
//
//    @Test
//    void login_Success() {
//        // Arrange
//        when(loginService.login(validCredentials)).thenReturn(validTokenPair);
//
//        // Act
//        ResponseEntity<AuthResponse> response = authController.login(validCredentials);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertEquals(validTokenPair.getAccessToken(), response.getBody().getAccessToken());
//        assertEquals(validTokenPair.getRefreshToken(), response.getBody().getRefreshToken());
//
//        // Проверяем cookie
//        HttpHeaders headers = response.getHeaders();
//        assertTrue(headers.containsKey(HttpHeaders.SET_COOKIE));
//        String cookieHeader = headers.getFirst(HttpHeaders.SET_COOKIE);
//        assertNotNull(cookieHeader);
//        assertTrue(cookieHeader.contains("refreshToken=valid-refresh-token"));
//        assertTrue(cookieHeader.contains("Max-Age=86400"));
//    }
//
//    @Test
//    void login_InvalidCredentials_ShouldReturnEmptyTokens() {
//        // Arrange
//        when(loginService.login(invalidCredentials)).thenReturn(invalidCredentialsTokenPair);
//
//        // Act
//        ResponseEntity<AuthResponse> response = authController.login(invalidCredentials);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertNull(response.getBody().getAccessToken());
//        assertNull(response.getBody().getRefreshToken());
//        assertEquals(BAD_CREDENTIALS, response.getBody().getErrorMessage());
//
//        // Не должно быть cookie при ошибке аутентификации
//        HttpHeaders headers = response.getHeaders();
//        assertFalse(headers.containsKey(HttpHeaders.SET_COOKIE));
//    }
//
//    @Test
//    void login_WithOtherErrorMessage_ShouldReturnWithCookie() {
//        // Arrange
//        AuthResponse otherErrorTokenPair = new AuthResponse()
//                .setAccessToken("some-token")
//                .setRefreshToken("some-refresh-token")
//                .setErrorMessage("Account locked");
//        when(loginService.login(any(CredentialsDto.class))).thenReturn(otherErrorTokenPair);
//
//        // Act
//        ResponseEntity<AuthResponse> response = authController.login(validCredentials);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNotNull(response.getBody());
//        assertEquals("Account locked", response.getBody().getErrorMessage());
//        assertNotNull(response.getBody().getAccessToken());
//        assertNotNull(response.getBody().getRefreshToken());
//
//        // Должна быть cookie даже при других ошибках
//        HttpHeaders headers = response.getHeaders();
//        assertTrue(headers.containsKey(HttpHeaders.SET_COOKIE));
//    }
//
//    @Test
//    void getCookie_ShouldCreateCorrectCookie() {
//        // Act
//        ResponseCookie cookie = ReflectionTestUtils.invokeMethod(authController, "getCookie", validTokenPair);
//
//        // Assert
//        assertNotNull(cookie);
//        assertEquals("refreshToken", cookie.getName());
//        assertEquals("valid-refresh-token", cookie.getValue());
//        assertTrue(cookie.isHttpOnly());
//        assertTrue(cookie.isSecure());
//        assertEquals("/", cookie.getPath());
//        assertEquals(86400, cookie.getMaxAge().getSeconds());
//        assertEquals("None", cookie.getSameSite());
//    }
//
//    @Test
//    void login_ServiceReturnsNull_ShouldHandleGracefully() {
//        // Arrange
//        when(loginService.login(validCredentials)).thenReturn(null);
//
//        // Act & Assert
//        assertThrows(NullPointerException.class, () -> {
//            authController.login(validCredentials);
//        });
//    }
//
//    @Test
//    void refreshToken_ServiceReturnsNull_ShouldHandleGracefully() {
//        // Arrange
//        when(tokenService.refreshToken(anyString())).thenReturn(null);
//
//        // Act & Assert
//        assertThrows(NullPointerException.class, () -> {
//            authController.refreshToken("refresh-token");
//        });
//    }
//
//    @Test
//    void getCookie_WithDifferentTTL_ShouldUseCorrectMaxAge() {
//        // Arrange
//        ReflectionTestUtils.setField(authController, "ttlRefreshToken", 3600); // 1 час
//
//        // Act
//        ResponseCookie cookie = ReflectionTestUtils.invokeMethod(authController, "getCookie", validTokenPair);
//
//        // Assert
//        assertNotNull(cookie);
//        assertEquals(3600, cookie.getMaxAge().getSeconds());
//    }
//
//    @Test
//    void getCookie_WithNullRefreshToken_ShouldCreateEmptyCookie() {
//        // Arrange
//        AuthResponse tokenPairWithNullRefresh = new AuthResponse()
//                .setAccessToken("access-token")
//                .setRefreshToken(null)
//                .setErrorMessage(null);
//
//        // Act
//        ResponseCookie cookie = ReflectionTestUtils.invokeMethod(authController, "getCookie", tokenPairWithNullRefresh);
//
//        // Assert
//        assertNotNull(cookie);
//        assertEquals("refreshToken", cookie.getName());
//        assertEquals("", cookie.getValue()); // Пустое значение для null refresh token
//        assertEquals(86400, cookie.getMaxAge().getSeconds());
//    }
//}