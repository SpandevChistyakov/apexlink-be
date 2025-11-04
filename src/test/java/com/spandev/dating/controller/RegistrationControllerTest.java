//package com.spandev.dating.controller;
//
//import com.spandev.dating.dto.ConfirmRegDto;
//import com.spandev.dating.dto.user.UserRegDto;
//import com.spandev.dating.entity.ReservedUser;
//import com.spandev.dating.entity.User;
//import com.spandev.dating.service.iface.RegisterService;
//import com.spandev.dating.service.iface.UserService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class RegistrationControllerTest {
//
//    @Mock
//    private RegisterService registerService;
//
//    @Mock
//    private UserService userService;
//
//    @InjectMocks
//    private RegistrationController registrationController;
//
//    private UserRegDto userRegDto;
//
//    private ConfirmRegDto confirmRegDto;
//
//    private User sampleUser;
//
//    private ReservedUser sampleReservedUser;
//
//    @BeforeEach
//    void setUp() {
//
//        userRegDto = new UserRegDto();
//        userRegDto.setLogin("testuser");
//        userRegDto.setEmail("test@example.com");
//        userRegDto.setPass("password123");
//
//        confirmRegDto = new ConfirmRegDto();
//        confirmRegDto.setEmail("test@example.com");
//        confirmRegDto.setToken(123456);
//
//        sampleUser = new User();
//        sampleUser.setId(1L);
//        sampleUser.setLogin("testuser");
//        sampleUser.setEmail("test@example.com");
//
//        sampleReservedUser = new ReservedUser();
//        sampleReservedUser.setId(1L);
//        sampleReservedUser.setLogin("testuser");
//        sampleReservedUser.setEmail("test@example.com");
//    }
//
//    @Test
//    void createUser_Success_ShouldReturnHttpStatus() {
//        // Arrange
//        when(registerService.createUser(confirmRegDto)).thenReturn(HttpStatus.CREATED);
//
//        // Act
//        ResponseEntity<Void> response = registrationController.createUser(confirmRegDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.CREATED, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(registerService, times(1)).createUser(confirmRegDto);
//    }
//
//    @Test
//    void createUser_ServiceReturnsConflict_ShouldReturnConflict() {
//        // Arrange
//        when(registerService.createUser(confirmRegDto)).thenReturn(HttpStatus.CONFLICT);
//
//        // Act
//        ResponseEntity<Void> response = registrationController.createUser(confirmRegDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(registerService, times(1)).createUser(confirmRegDto);
//    }
//
//    @Test
//    void createUser_ServiceReturnsBadRequest_ShouldReturnBadRequest() {
//        // Arrange
//        when(registerService.createUser(confirmRegDto)).thenReturn(HttpStatus.BAD_REQUEST);
//
//        // Act
//        ResponseEntity<Void> response = registrationController.createUser(confirmRegDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(registerService, times(1)).createUser(confirmRegDto);
//    }
//
//    @Test
//    void reserveUser_Success_ShouldReturnHttpStatus() {
//        // Arrange
//        when(registerService.reserveUser(userRegDto)).thenReturn(HttpStatus.OK);
//
//        // Act
//        ResponseEntity<Void> response = registrationController.reserveUser(userRegDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(registerService, times(1)).reserveUser(userRegDto);
//    }
//
//    @Test
//    void reserveUser_ServiceReturnsConflict_ShouldReturnConflict() {
//        // Arrange
//        when(registerService.reserveUser(userRegDto)).thenReturn(HttpStatus.CONFLICT);
//
//        // Act
//        ResponseEntity<Void> response = registrationController.reserveUser(userRegDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(registerService, times(1)).reserveUser(userRegDto);
//    }
//
//    @Test
//    void deleteReservedUser_Success_ShouldReturnHttpStatus() {
//        // Arrange
//        when(registerService.deleteReservedUser(userRegDto)).thenReturn(HttpStatus.OK);
//
//        // Act
//        ResponseEntity<Void> response = registrationController.deleteReservedUser(userRegDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(registerService, times(1)).deleteReservedUser(userRegDto);
//    }
//
//    @Test
//    void deleteReservedUser_ServiceReturnsNotFound_ShouldReturnNotFound() {
//        // Arrange
//        when(registerService.deleteReservedUser(userRegDto)).thenReturn(HttpStatus.NOT_FOUND);
//
//        // Act
//        ResponseEntity<Void> response = registrationController.deleteReservedUser(userRegDto);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
//        assertNull(response.getBody());
//        verify(registerService, times(1)).deleteReservedUser(userRegDto);
//    }
//
//    @Test
//    void emailAvailable_WhenBothEmpty_ShouldReturnTrue() {
//        // Arrange
//        String email = "new@example.com";
//        when(registerService.findByEmail(email)).thenReturn(Optional.empty());
//        when(registerService.findByReservedEmail(email)).thenReturn(Optional.empty());
//
//        // Act
//        ResponseEntity<Boolean> response = registrationController.emailAvailable(email);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertTrue(response.getBody());
//        verify(registerService, times(1)).findByEmail(email);
//        verify(registerService, times(1)).findByReservedEmail(email);
//    }
//
//    @Test
//    void emailAvailable_WhenUserExists_ShouldReturnFalse() {
//        // Arrange
//        String email = "existing@example.com";
//        when(registerService.findByEmail(email)).thenReturn(Optional.of(sampleUser));
//        // Разрешаем вызов findByReservedEmail, но не проверяем строго
//        when(registerService.findByReservedEmail(email)).thenReturn(Optional.empty());
//
//        // Act
//        ResponseEntity<Boolean> response = registrationController.emailAvailable(email);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertFalse(response.getBody());
//
//        verify(registerService, times(1)).findByEmail(email);
//        // findByReservedEmail МОЖЕТ быть вызван, поэтому не используем
//    }
//
//    @Test
//    void emailAvailable_WhenReservedUserExists_ShouldReturnFalse() {
//        // Arrange
//        String email = "reserved@example.com";
//        when(registerService.findByEmail(email)).thenReturn(Optional.empty());
//        when(registerService.findByReservedEmail(email)).thenReturn(Optional.of(sampleReservedUser));
//
//        // Act
//        ResponseEntity<Boolean> response = registrationController.emailAvailable(email);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertFalse(response.getBody());
//        verify(registerService, times(1)).findByEmail(email);
//        verify(registerService, times(1)).findByReservedEmail(email);
//    }
//
//    @Test
//    void emailAvailable_WhenBothExist_ShouldReturnFalse() {
//        // Arrange
//        String email = "both@example.com";
//        when(registerService.findByEmail(email)).thenReturn(Optional.of(sampleUser));
//        when(registerService.findByReservedEmail(email)).thenReturn(Optional.of(sampleReservedUser));
//
//        // Act
//        ResponseEntity<Boolean> response = registrationController.emailAvailable(email);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertFalse(response.getBody());
//        verify(registerService, times(1)).findByEmail(email);
//        // findByReservedEmail МОЖЕТ быть вызван, поэтому не используем
//    }
//
//    @Test
//    void emailAvailable_WithEmptyEmail_ShouldCheckAvailability() {
//        // Arrange
//        String email = "";
//        when(registerService.findByEmail(email)).thenReturn(Optional.empty());
//        when(registerService.findByReservedEmail(email)).thenReturn(Optional.empty());
//
//        // Act
//        ResponseEntity<Boolean> response = registrationController.emailAvailable(email);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertTrue(response.getBody());
//        verify(registerService, times(1)).findByEmail(email);
//        verify(registerService, times(1)).findByReservedEmail(email);
//    }
//
//    @Test
//    void emailAvailable_WithNullEmail_ShouldCheckAvailability() {
//        // Arrange
//        String email = null;
//        when(registerService.findByEmail(email)).thenReturn(Optional.empty());
//        when(registerService.findByReservedEmail(email)).thenReturn(Optional.empty());
//
//        // Act
//        ResponseEntity<Boolean> response = registrationController.emailAvailable(email);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertTrue(response.getBody());
//        verify(registerService, times(1)).findByEmail(email);
//        verify(registerService, times(1)).findByReservedEmail(email);
//    }
//
//    @Test
//    void emailAvailable_ServiceThrowsException_ShouldPropagateException() {
//        // Arrange
//        String email = "error@example.com";
//        when(registerService.findByEmail(email))
//                .thenThrow(new RuntimeException("Database error"));
//
//        // Act & Assert
//        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
//            registrationController.emailAvailable(email);
//        });
//
//        assertEquals("Database error", exception.getMessage());
//        verify(registerService, times(1)).findByEmail(email);
//        verify(registerService, times(0)).findByReservedEmail(email);
//    }
//
//    @Test
//    void createUser_ServiceThrowsException_ShouldPropagateException() {
//        // Arrange
//        when(registerService.createUser(confirmRegDto))
//                .thenThrow(new RuntimeException("Creation error"));
//
//        // Act & Assert
//        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
//            registrationController.createUser(confirmRegDto);
//        });
//
//        assertEquals("Creation error", exception.getMessage());
//        verify(registerService, times(1)).createUser(confirmRegDto);
//    }
//
//    @Test
//    void reserveUser_ServiceThrowsException_ShouldPropagateException() {
//        // Arrange
//        when(registerService.reserveUser(userRegDto))
//                .thenThrow(new RuntimeException("Reservation error"));
//
//        // Act & Assert
//        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
//            registrationController.reserveUser(userRegDto);
//        });
//
//        assertEquals("Reservation error", exception.getMessage());
//        verify(registerService, times(1)).reserveUser(userRegDto);
//    }
//
//    @Test
//    void deleteReservedUser_ServiceThrowsException_ShouldPropagateException() {
//        // Arrange
//        when(registerService.deleteReservedUser(userRegDto))
//                .thenThrow(new RuntimeException("Deletion error"));
//
//        // Act & Assert
//        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
//            registrationController.deleteReservedUser(userRegDto);
//        });
//
//        assertEquals("Deletion error", exception.getMessage());
//        verify(registerService, times(1)).deleteReservedUser(userRegDto);
//    }
//
//    @Test
//    void emailAvailable_WithSpecialCharacters_ShouldHandleCorrectly() {
//        // Arrange
//        String email = "test+tag@example.com";
//        when(registerService.findByEmail(email)).thenReturn(Optional.empty());
//        when(registerService.findByReservedEmail(email)).thenReturn(Optional.empty());
//
//        // Act
//        ResponseEntity<Boolean> response = registrationController.emailAvailable(email);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertTrue(response.getBody());
//        verify(registerService, times(1)).findByEmail(email);
//        verify(registerService, times(1)).findByReservedEmail(email);
//    }
//
//    @Test
//    void emailAvailable_WithUppercaseEmail_ShouldCheckCaseInsensitive() {
//        // Arrange
//        String email = "TEST@EXAMPLE.COM";
//        when(registerService.findByEmail(email)).thenReturn(Optional.empty());
//        when(registerService.findByReservedEmail(email)).thenReturn(Optional.empty());
//
//        // Act
//        ResponseEntity<Boolean> response = registrationController.emailAvailable(email);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        assertTrue(response.getBody());
//        verify(registerService, times(1)).findByEmail(email);
//        verify(registerService, times(1)).findByReservedEmail(email);
//    }
//}