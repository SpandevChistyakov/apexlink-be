//package com.spandev.dating.service;
//
//import com.spandev.dating.dto.ConfirmRegDto;
//import com.spandev.dating.dto.user.UserRegDto;
//import com.spandev.dating.entity.ReservedUser;
//import com.spandev.dating.entity.Role;
//import com.spandev.dating.entity.User;
//import com.spandev.dating.repository.ReservedUserRepository;
//import com.spandev.dating.repository.UserRepository;
//import com.spandev.dating.service.iface.EmailService;
//import com.spandev.dating.service.iface.RoleService;
//import com.spandev.dating.service.iface.UserService;
//import com.spandev.dating.service.impl.RegisterServiceImpl;
//import com.spandev.dating.service.impl.UserUtilService;
//import com.spandev.dating.validator.iface.DataValidator;
//import com.spandev.dating.validator.iface.NewUserValidator;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.dao.DataAccessException;
//import org.springframework.http.HttpStatus;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.test.util.ReflectionTestUtils;
//
//import java.util.Date;
//import java.util.Optional;
//
//import static com.spandev.dating.constant.Constants.SIMPLE_USER_ROLE;
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class RegisterServiceImplTest {
//
//    @Mock
//    private UserRepository userRepository;
//
//    @Mock
//    private ReservedUserRepository reservedUserRepository;
//
//    @Mock
//    private UserService userService;
//
//    @Mock
//    private UserUtilService utilService;
//
//    @Mock
//    private PasswordEncoder encoder;
//
//    @Mock
//    private RoleService roleService;
//
//    @Mock
//    private NewUserValidator newUserValidator;
//
//    @Mock
//    private DataValidator dataValidator;
//
//    @Mock
//    private EmailService emailService;
//
//    @InjectMocks
//    private RegisterServiceImpl registerService;
//
//    private UserRegDto userRegDto;
//
//    private ConfirmRegDto confirmRegDto;
//
//    private ReservedUser reservedUser;
//
//    private User user;
//
//    private Role simpleUserRole;
//
//    @BeforeEach
//    void setUp() {
//
//        userRegDto = new UserRegDto()
//                .setName("Иван Иванов")
//                .setEmail("ivan@example.com")
//                .setBirthDate("15.05.1990")
//                .setGender("m")
//                .setGoal("FRIENDSHIP")
//                .setCityId(1L)
//                .setTimeMark(123);
//
//        confirmRegDto = new ConfirmRegDto()
//                .setEmail("ivan@example.com")
//                .setToken(12345)
//                .setTimeMark(123);
//
//        reservedUser = new ReservedUser()
//                .setId(1L)
//                .setLogin("ivan")
//                .setEmail("ivan@example.com")
//                .setName("Иван Иванов")
//                .setBirthDate(new Date())
//                .setGender("m")
//                .setGoal("FRIENDSHIP")
//                .setCityId(1L)
//                .setTimeMark(123L)
//                .setConfirmToken(12345)
//                .setPass("encodedPassword");
//
//        user = new User()
//                .setId(1L)
//                .setLogin("ivan")
//                .setEmail("ivan@example.com")
//                .setName("Иван Иванов");
//
//        simpleUserRole = new Role()
//                .setId(1L)
//                .setRoleName(SIMPLE_USER_ROLE);
//    }
//
//    @Test
//    void createUser_ValidData_ShouldReturnOk() {
//        // Arrange
//        when(dataValidator.validateEmail(confirmRegDto.getEmail())).thenReturn(true);
//        when(dataValidator.validateReserveNewUserToken(confirmRegDto.getToken())).thenReturn(true);
//        when(dataValidator.validateReserveNewUserTimeMark(confirmRegDto.getTimeMark())).thenReturn(true);
//        when(reservedUserRepository.findByEmailAndTimeMark(confirmRegDto.getEmail(), confirmRegDto.getTimeMark()))
//                .thenReturn(Optional.of(reservedUser));
//        when(utilService.buildUser(any(UserRegDto.class))).thenReturn(user);
//        when(roleService.findByRoleName(SIMPLE_USER_ROLE)).thenReturn(simpleUserRole);
//        when(userRepository.save(user)).thenReturn(user);
//
//        // Act
//        HttpStatus result = registerService.createUser(confirmRegDto);
//
//        // Assert
//        assertEquals(HttpStatus.OK, result);
//        verify(reservedUserRepository, times(1)).delete(reservedUser);
//        verify(userRepository, times(1)).save(user);
//        verify(roleService, times(1)).findByRoleName(SIMPLE_USER_ROLE);
//    }
//
//    @Test
//    void createUser_InvalidEmail_ShouldReturnBadRequest() {
//        // Arrange
//        when(dataValidator.validateEmail(confirmRegDto.getEmail())).thenReturn(false);
//
//        // Act
//        HttpStatus result = registerService.createUser(confirmRegDto);
//
//        // Assert
//        assertEquals(HttpStatus.BAD_REQUEST, result);
//        verify(reservedUserRepository, never()).findByEmailAndTimeMark(anyString(), anyLong());
//    }
//
//    @Test
//    void createUser_ReservedUserNotFound_ShouldReturnBadRequest() {
//        // Arrange
//        when(dataValidator.validateEmail(confirmRegDto.getEmail())).thenReturn(true);
//        when(dataValidator.validateReserveNewUserToken(confirmRegDto.getToken())).thenReturn(true);
//        when(dataValidator.validateReserveNewUserTimeMark(confirmRegDto.getTimeMark())).thenReturn(true);
//        when(reservedUserRepository.findByEmailAndTimeMark(confirmRegDto.getEmail(), confirmRegDto.getTimeMark()))
//                .thenReturn(Optional.empty());
//
//        // Act
//        HttpStatus result = registerService.createUser(confirmRegDto);
//
//        // Assert
//        assertEquals(HttpStatus.BAD_REQUEST, result);
//    }
//
//    @Test
//    void createUser_TokenMismatch_ShouldReturnBadRequest() {
//        // Arrange
//        when(dataValidator.validateEmail(confirmRegDto.getEmail())).thenReturn(true);
//        when(dataValidator.validateReserveNewUserToken(confirmRegDto.getToken())).thenReturn(true);
//        when(dataValidator.validateReserveNewUserTimeMark(confirmRegDto.getTimeMark())).thenReturn(true);
//
//        ReservedUser wrongTokenUser = new ReservedUser()
//                .setConfirmToken(99999); // Wrong token
//        when(reservedUserRepository.findByEmailAndTimeMark(confirmRegDto.getEmail(), confirmRegDto.getTimeMark()))
//                .thenReturn(Optional.of(wrongTokenUser));
//
//        // Act
//        HttpStatus result = registerService.createUser(confirmRegDto);
//
//        // Assert
//        assertEquals(HttpStatus.BAD_REQUEST, result);
//    }
//
//    @Test
//    void reserveUser_ValidData_ShouldReturnOk() {
//        // Arrange
//        when(newUserValidator.validateNewUserData(userRegDto)).thenReturn(true);
//        when(userService.findByEmail(userRegDto.getEmail())).thenReturn(Optional.empty());
//        when(reservedUserRepository.findByEmail(userRegDto.getEmail())).thenReturn(Optional.empty());
//        when(encoder.encode(anyString())).thenReturn("encodedPassword");
//        when(reservedUserRepository.save(any(ReservedUser.class))).thenReturn(reservedUser);
//
//        // Act
//        HttpStatus result = registerService.reserveUser(userRegDto);
//
//        // Assert
//        assertEquals(HttpStatus.OK, result);
//        verify(emailService, times(1)).sendNewUserEmail(anyString(), anyInt(), anyString(), anyString());
//        verify(reservedUserRepository, times(1)).save(any(ReservedUser.class));
//    }
//
//    @Test
//    void reserveUser_InvalidUserData_ShouldReturnBadRequest() {
//        // Arrange
//        when(newUserValidator.validateNewUserData(userRegDto)).thenReturn(false);
//
//        // Act
//        HttpStatus result = registerService.reserveUser(userRegDto);
//
//        // Assert
//        assertEquals(HttpStatus.BAD_REQUEST, result);
//        verify(reservedUserRepository, never()).save(any(ReservedUser.class));
//    }
//
//    @Test
//    void reserveUser_EmailAlreadyUsed_ShouldReturnConflict() {
//        // Arrange
//        when(newUserValidator.validateNewUserData(userRegDto)).thenReturn(true);
//        when(userService.findByEmail(userRegDto.getEmail())).thenReturn(Optional.of(user));
//
//        // Act
//        HttpStatus result = registerService.reserveUser(userRegDto);
//
//        // Assert
//        assertEquals(HttpStatus.CONFLICT, result);
//        verify(reservedUserRepository, never()).save(any(ReservedUser.class));
//    }
//
//    @Test
//    void reserveUser_EmailAlreadyReserved_ShouldReturnConflict() {
//        // Arrange
//        when(newUserValidator.validateNewUserData(userRegDto)).thenReturn(true);
//        when(userService.findByEmail(userRegDto.getEmail())).thenReturn(Optional.empty());
//        when(reservedUserRepository.findByEmail(userRegDto.getEmail())).thenReturn(Optional.of(reservedUser));
//
//        // Act
//        HttpStatus result = registerService.reserveUser(userRegDto);
//
//        // Assert
//        assertEquals(HttpStatus.CONFLICT, result);
//        verify(reservedUserRepository, never()).save(any(ReservedUser.class));
//    }
//
//    @Test
//    void deleteReservedUser_Success_ShouldReturnOk() {
//        // Arrange
//        doNothing().when(reservedUserRepository).deleteByEmailAndTimeMark(userRegDto.getEmail(), userRegDto.getTimeMark());
//
//        // Act
//        HttpStatus result = registerService.deleteReservedUser(userRegDto);
//
//        // Assert
//        assertEquals(HttpStatus.OK, result);
//        verify(reservedUserRepository, times(1)).deleteByEmailAndTimeMark(userRegDto.getEmail(), userRegDto.getTimeMark());
//    }
//
//    @Test
//    void deleteReservedUser_DataAccessException_ShouldReturnInternalServerError() {
//        // Arrange
//        doThrow(new DataAccessException("DB error") {
//        }).when(reservedUserRepository)
//                .deleteByEmailAndTimeMark(userRegDto.getEmail(), userRegDto.getTimeMark());
//
//        // Act
//        HttpStatus result = registerService.deleteReservedUser(userRegDto);
//
//        // Assert
//        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result);
//    }
//
//    @Test
//    void findByReservedEmail_UserExists_ShouldReturnUser() {
//        // Arrange
//        when(reservedUserRepository.findByEmail("test@example.com")).thenReturn(Optional.of(reservedUser));
//
//        // Act
//        Optional<ReservedUser> result = registerService.findByReservedEmail("test@example.com");
//
//        // Assert
//        assertTrue(result.isPresent());
//        assertEquals(reservedUser, result.get());
//    }
//
//    @Test
//    void findByReservedEmail_UserNotExists_ShouldReturnEmpty() {
//        // Arrange
//        when(reservedUserRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
//
//        // Act
//        Optional<ReservedUser> result = registerService.findByReservedEmail("test@example.com");
//
//        // Assert
//        assertFalse(result.isPresent());
//    }
//
//    @Test
//    void findByEmail_UserExists_ShouldReturnUser() {
//        // Arrange
//        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
//
//        // Act
//        Optional<User> result = registerService.findByEmail("test@example.com");
//
//        // Assert
//        assertTrue(result.isPresent());
//        assertEquals(user, result.get());
//    }
//
//    @Test
//    void findByEmail_UserNotExists_ShouldReturnEmpty() {
//        // Arrange
//        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
//
//        // Act
//        Optional<User> result = registerService.findByEmail("test@example.com");
//
//        // Assert
//        assertFalse(result.isPresent());
//    }
//
//    @Test
//    void genPass_ShouldGenerateValidPassword() {
//        // Act
//        String password = ReflectionTestUtils.invokeMethod(
//                registerService, "genPass");
//
//        // Assert
//        assertNotNull(password);
//        assertEquals(12, password.length());
//        // Проверяем что пароль содержит хотя бы по одному символу каждого типа
//        assertTrue(password.matches(".*[A-Z].*")); // uppercase
//        assertTrue(password.matches(".*[a-z].*")); // lowercase
//        assertTrue(password.matches(".*[0-9].*")); // digits
//        assertTrue(password.matches(".*[!@#$%^&*].*")); // special
//    }
//
//    @Test
//    void buildLogin_WithRussianName_ShouldGenerateLatinLogin() {
//        // Act
//        String login = ReflectionTestUtils.invokeMethod(
//                registerService, "buildLogin", "Иван Иванов");
//
//        // Assert
//        assertNotNull(login);
//        assertTrue(login.matches("[a-zA-Z0-9]+")); // только латинские буквы и цифры
//    }
//
//    @Test
//    void buildLogin_WithEnglishName_ShouldGenerateSameLogin() {
//        // Act
//        String login = ReflectionTestUtils.invokeMethod(
//                registerService, "buildLogin", "John Doe");
//
//        // Assert
//        assertNotNull(login);
//        assertEquals("john", login.toLowerCase());
//    }
//
//    @Test
//    void createUser_WithFakeEmail_ShouldMarkUserAsFake() {
//        // Arrange
//        confirmRegDto.setEmail("test__fake__@example.com");
//        reservedUser.setEmail("test__fake__@example.com");
//        user.setEmail("test__fake__@example.com");
//
//        when(dataValidator.validateEmail(confirmRegDto.getEmail())).thenReturn(true);
//        when(dataValidator.validateReserveNewUserToken(confirmRegDto.getToken())).thenReturn(true);
//        when(dataValidator.validateReserveNewUserTimeMark(confirmRegDto.getTimeMark())).thenReturn(true);
//        when(reservedUserRepository.findByEmailAndTimeMark(confirmRegDto.getEmail(), confirmRegDto.getTimeMark()))
//                .thenReturn(Optional.of(reservedUser));
//        when(utilService.buildUser(any(UserRegDto.class))).thenReturn(user);
//        when(roleService.findByRoleName(SIMPLE_USER_ROLE)).thenReturn(simpleUserRole);
//        when(userRepository.save(user)).thenReturn(user);
//
//        // Act
//        HttpStatus result = registerService.createUser(confirmRegDto);
//
//        // Assert
//        assertEquals(HttpStatus.OK, result);
//        assertTrue(user.getFake());
//    }
//}