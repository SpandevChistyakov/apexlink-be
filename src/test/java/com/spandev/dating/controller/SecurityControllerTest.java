//package com.spandev.dating.controller;
//
//import com.spandev.dating.dto.security.ChangePassDto;
//import com.spandev.dating.dto.security.RestorePassDto;
//import com.spandev.dating.securityservice.iface.PasswordService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.dao.DataAccessException;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class SecurityControllerTest {
//
//    @Mock
//    private PasswordService passwordService;
//
//    @InjectMocks
//    private SecurityController securityController;
//
//    private RestorePassDto restorePassDto;
//
//    private ChangePassDto changePassDto;
//
//    @BeforeEach
//    void setUp() {
//
//        restorePassDto = new RestorePassDto();
//        restorePassDto.setEmail("user@example.com");
//
//        changePassDto = new ChangePassDto();
//        changePassDto.setToken("reset-token-123");
//        changePassDto.setNewPassword("newSecurePassword123");
//    }
//
//    @Test
//    void restorePass_Success_ShouldReturnOk() {
//        // Arrange
//        when(passwordService.restorePass(restorePassDto)).thenReturn(HttpStatus.OK);
//
//        // Act
//        ResponseEntity<Void> response = securityController.restorePass(restorePassDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(passwordService, times(1)).restorePass(restorePassDto);
//    }
//
//    @Test
//    void restorePass_UserNotFound_ShouldReturnNotFound() {
//        // Arrange
//        when(passwordService.restorePass(restorePassDto)).thenReturn(HttpStatus.NOT_FOUND);
//
//        // Act
//        ResponseEntity<Void> response = securityController.restorePass(restorePassDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(passwordService, times(1)).restorePass(restorePassDto);
//    }
//
//    @Test
//    void restorePass_ServiceReturnsBadRequest_ShouldReturnBadRequest() {
//        // Arrange
//        when(passwordService.restorePass(restorePassDto)).thenReturn(HttpStatus.BAD_REQUEST);
//
//        // Act
//        ResponseEntity<Void> response = securityController.restorePass(restorePassDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(passwordService, times(1)).restorePass(restorePassDto);
//    }
//
//    @Test
//    void validateResetPassToken_ValidToken_ShouldReturnOk() {
//        // Arrange
//        String token = "valid-reset-token";
//        when(passwordService.validateResetPassToken(token)).thenReturn(HttpStatus.OK);
//
//        // Act
//        ResponseEntity<Void> response = securityController.validateResetPassToken(token);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(passwordService, times(1)).validateResetPassToken(token);
//    }
//
//    @Test
//    void validateResetPassToken_InvalidToken_ShouldReturnBadRequest() {
//        // Arrange
//        String token = "invalid-token";
//        when(passwordService.validateResetPassToken(token)).thenReturn(HttpStatus.BAD_REQUEST);
//
//        // Act
//        ResponseEntity<Void> response = securityController.validateResetPassToken(token);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(passwordService, times(1)).validateResetPassToken(token);
//    }
//
//    @Test
//    void validateResetPassToken_ExpiredToken_ShouldReturnGone() {
//        // Arrange
//        String token = "expired-token";
//        when(passwordService.validateResetPassToken(token)).thenReturn(HttpStatus.GONE);
//
//        // Act
//        ResponseEntity<Void> response = securityController.validateResetPassToken(token);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.GONE, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(passwordService, times(1)).validateResetPassToken(token);
//    }
//
//    @Test
//    void validateResetPassToken_EmptyToken_ShouldHandle() {
//        // Arrange
//        String token = "";
//        when(passwordService.validateResetPassToken(token)).thenReturn(HttpStatus.BAD_REQUEST);
//
//        // Act
//        ResponseEntity<Void> response = securityController.validateResetPassToken(token);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//        verify(passwordService, times(1)).validateResetPassToken(token);
//    }
//
//    @Test
//    void validateResetPassToken_NullToken_ShouldHandle() {
//        // Arrange
//        when(passwordService.validateResetPassToken(null)).thenReturn(HttpStatus.BAD_REQUEST);
//
//        // Act
//        ResponseEntity<Void> response = securityController.validateResetPassToken(null);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//        verify(passwordService, times(1)).validateResetPassToken(null);
//    }
//
//    @Test
//    void changePassword_Success_ShouldReturnOk() {
//        // Arrange
//        when(passwordService.changePassword(changePassDto)).thenReturn(HttpStatus.OK);
//
//        // Act
//        ResponseEntity<Void> response = securityController.changePassword(changePassDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(passwordService, times(1)).changePassword(changePassDto);
//    }
//
//    @Test
//    void changePassword_InvalidToken_ShouldReturnBadRequest() {
//        // Arrange
//        when(passwordService.changePassword(changePassDto)).thenReturn(HttpStatus.BAD_REQUEST);
//
//        // Act
//        ResponseEntity<Void> response = securityController.changePassword(changePassDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(passwordService, times(1)).changePassword(changePassDto);
//    }
//
//    @Test
//    void changePassword_WeakPassword_ShouldReturnUnprocessableEntity() {
//        // Arrange
//        when(passwordService.changePassword(changePassDto)).thenReturn(HttpStatus.UNPROCESSABLE_ENTITY);
//
//        // Act
//        ResponseEntity<Void> response = securityController.changePassword(changePassDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(passwordService, times(1)).changePassword(changePassDto);
//    }
//
//    @Test
//    void changePassword_WithNullDto_ShouldHandle() {
//        // Arrange
//        when(passwordService.changePassword(null)).thenReturn(HttpStatus.BAD_REQUEST);
//
//        // Act
//        ResponseEntity<Void> response = securityController.changePassword(null);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//        verify(passwordService, times(1)).changePassword(null);
//    }
//
//    @Test
//    void handleException_DataAccessException_ShouldReturnInternalServerError() {
//        // Arrange
//        DataAccessException exception = new DataAccessException("Database error") {
//        };
//
//        // Act
//        ResponseEntity<String> response = securityController.handleException(exception);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//        assertEquals("ОШИБКА! Не могу сохранить данные", response.getBody());
//    }
//
//    @Test
//    void handleException_GenericException_ShouldReturnInternalServerError() {
//        // Arrange
//        Exception exception = new RuntimeException("Some error");
//
//        // Act
//        ResponseEntity<String> response = securityController.handleException(exception);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
//        assertEquals("ОШИБКА! Не могу сохранить данные", response.getBody());
//    }
//
//    @Test
//    void restorePass_ServiceThrowsException_ShouldPropagateException() {
//        // Arrange
//        when(passwordService.restorePass(restorePassDto))
//                .thenThrow(new RuntimeException("Service error"));
//
//        // Act & Assert
//        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
//            securityController.restorePass(restorePassDto);
//        });
//
//        assertEquals("Service error", exception.getMessage());
//        verify(passwordService, times(1)).restorePass(restorePassDto);
//    }
//
//    @Test
//    void validateResetPassToken_ServiceThrowsException_ShouldPropagateException() {
//        // Arrange
//        String token = "test-token";
//        when(passwordService.validateResetPassToken(token))
//                .thenThrow(new RuntimeException("Validation error"));
//
//        // Act & Assert
//        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
//            securityController.validateResetPassToken(token);
//        });
//
//        assertEquals("Validation error", exception.getMessage());
//        verify(passwordService, times(1)).validateResetPassToken(token);
//    }
//
//    @Test
//    void changePassword_ServiceThrowsException_ShouldPropagateException() {
//        // Arrange
//        when(passwordService.changePassword(changePassDto))
//                .thenThrow(new RuntimeException("Change password error"));
//
//        // Act & Assert
//        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
//            securityController.changePassword(changePassDto);
//        });
//
//        assertEquals("Change password error", exception.getMessage());
//        verify(passwordService, times(1)).changePassword(changePassDto);
//    }
//
//    @Test
//    void restorePass_WithDifferentHttpStatuses_ShouldReturnCorrectStatus() {
//        // Test various HTTP statuses that might be returned
//        HttpStatus[] statuses = {
//                HttpStatus.ACCEPTED,
//                HttpStatus.TOO_MANY_REQUESTS,
//                HttpStatus.SERVICE_UNAVAILABLE
//        };
//
//        for (HttpStatus status : statuses) {
//            // Arrange
//            when(passwordService.restorePass(restorePassDto)).thenReturn(status);
//
//            // Act
//            ResponseEntity<Void> response = securityController.restorePass(restorePassDto);
//
//            // Assert
//            assertEquals(status, response.getStatusCode());
//            assertNull(response.getBody());
//        }
//    }
//}