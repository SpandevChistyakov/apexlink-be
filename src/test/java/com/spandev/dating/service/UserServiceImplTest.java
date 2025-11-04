//package com.spandev.dating.service;
//
//import com.spandev.dating.dto.user.UserEntityDto;
//import com.spandev.dating.dto.user.UserGalleryDto;
//import com.spandev.dating.dto.user.UserProfileDto;
//import com.spandev.dating.dto.user.UserUpdDto;
//import com.spandev.dating.entity.AutoPortrait;
//import com.spandev.dating.entity.User;
//import com.spandev.dating.mapper.UserMapper;
//import com.spandev.dating.repository.AutoPortraitRepository;
//import com.spandev.dating.repository.UserRepository;
//import com.spandev.dating.service.impl.UserServiceImpl;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.NoSuchElementException;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class UserServiceImplTest {
//
//    @Mock
//    private UserRepository userRepository;
//
//    @Mock
//    private RangeRepository rangeRepository;
//
//    @Mock
//    private UserMapper userMapper;
//
//    @Mock
//    private AutoPortraitRepository autoPortraitRepository;
//
//    @InjectMocks
//    private UserServiceImpl userService;
//
//    private User user;
//
//    private Range range;
//
//    private AutoPortrait portrait;
//
//    private UserEntityDto userEntityDto;
//
//    private UserGalleryDto userGalleryDto;
//
//    private UserProfileDto userProfileDto;
//
//    private UserUpdDto userUpdDto;
//
//    @BeforeEach
//    void setUp() {
//
//        user = new User()
//                .setId(1L)
//                .setLogin("testuser")
//                .setEmail("test@example.com")
//                .setName("Test User")
//                .setLastActive(LocalDateTime.now().minusHours(1));
//
//        range = new Range()
//                .setId(1L)
//                .setUser(user);
//
//        portrait = new AutoPortrait()
//                .setId(1L)
//                .setUser(user);
////                .setDescription("Test description");
//
//        userEntityDto = new UserEntityDto()
//                .setUserId(1L)
//                .setLogin("testuser")
//                .setName("Test User");
//
//        userGalleryDto = new UserGalleryDto()
//                .setId(1L)
//                .setLogin("testuser")
//                .setName("Test User");
//
//        userProfileDto = new UserProfileDto()
//                .setId(1L)
//                .setLogin("testuser")
//                .setName("Test User");
//
//        userUpdDto = new UserUpdDto()
//                .setLogin("testuser")
//                .setName("Updated Name")
//                .setStatus("Статус пользователя...");
//    }
//
//    @Test
//    void findByLogin_UserExists_ShouldReturnUser() {
//        // Arrange
//        when(userRepository.findByLogin("testuser")).thenReturn(Optional.of(user));
//
//        // Act
//        Optional<User> result = userService.findByLogin("testuser");
//
//        // Assert
//        assertTrue(result.isPresent());
//        assertEquals(user, result.get());
//        verify(userRepository, times(1)).findByLogin("testuser");
//    }
//
//    @Test
//    void findByLogin_UserNotExists_ShouldReturnEmpty() {
//        // Arrange
//        when(userRepository.findByLogin("nonexistent")).thenReturn(Optional.empty());
//
//        // Act
//        Optional<User> result = userService.findByLogin("nonexistent");
//
//        // Assert
//        assertFalse(result.isPresent());
//        verify(userRepository, times(1)).findByLogin("nonexistent");
//    }
//
//    @Test
//    void findByEmail_UserExists_ShouldReturnUser() {
//        // Arrange
//        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
//
//        // Act
//        Optional<User> result = userService.findByEmail("test@example.com");
//
//        // Assert
//        assertTrue(result.isPresent());
//        assertEquals(user, result.get());
//        verify(userRepository, times(1)).findByEmail("test@example.com");
//    }
//
//    @Test
//    void findByEmail_UserNotExists_ShouldReturnEmpty() {
//        // Arrange
//        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());
//
//        // Act
//        Optional<User> result = userService.findByEmail("nonexistent@example.com");
//
//        // Assert
//        assertFalse(result.isPresent());
//        verify(userRepository, times(1)).findByEmail("nonexistent@example.com");
//    }
//
//    @Test
//    void buildUserEntityDto_UserExists_ShouldReturnDto() {
//        // Arrange
//        when(userRepository.findByLogin("testuser")).thenReturn(Optional.of(user));
//        when(userMapper.userToEntityDto(user)).thenReturn(userEntityDto);
//
//        // Act
//        UserEntityDto result = userService.buildUserEntityDto("testuser");
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1L, result.getUserId());
//        assertEquals("testuser", result.getLogin());
//        verify(userMapper, times(1)).userToEntityDto(user);
//    }
//
//    @Test
//    void buildUserEntityDto_UserNotExists_ShouldReturnNull() {
//        // Arrange
//        when(userRepository.findByLogin("nonexistent")).thenReturn(Optional.empty());
//
//        // Act
//        UserEntityDto result = userService.buildUserEntityDto("nonexistent");
//
//        // Assert
//        assertNull(result);
//        verify(userMapper, never()).userToEntityDto(any());
//    }
//
//    @Test
//    void buildGalleryUsersList_WithRanges_ShouldReturnGalleryDtos() {
//        // Arrange
//        List<Range> ranges = List.of(range);
//        when(rangeRepository.findAllByOrderByIdDesc()).thenReturn(ranges);
//        when(userMapper.userToUserGalleryDto(user)).thenReturn(userGalleryDto);
//
//        // Act
//        List<UserGalleryDto> result = userService.buildGalleryUsersList();
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(1, result.size());
//        assertEquals(userGalleryDto, result.get(0));
//        verify(rangeRepository, times(1)).findAllByOrderByIdDesc();
//        verify(userMapper, times(1)).userToUserGalleryDto(user);
//    }
//
//    @Test
//    void buildGalleryUsersList_EmptyRanges_ShouldReturnEmptyList() {
//        // Arrange
//        when(rangeRepository.findAllByOrderByIdDesc()).thenReturn(List.of());
//
//        // Act
//        List<UserGalleryDto> result = userService.buildGalleryUsersList();
//
//        // Assert
//        assertNotNull(result);
//        assertTrue(result.isEmpty());
//        verify(rangeRepository, times(1)).findAllByOrderByIdDesc();
//        verify(userMapper, never()).userToUserGalleryDto(any());
//    }
//
//    @Test
//    void updLastActive_UserExists_ShouldUpdateLastActive() {
//        // Arrange
//        LocalDateTime initialTime = user.getLastActive();
//        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
//
//        // Assert
//        assertNotNull(user.getLastActive());
//        assertNotEquals(initialTime, user.getLastActive());
//        verify(userRepository, times(1)).findById(1L);
//    }
//
//    @Test
//    void updLastActive_UserNotExists_ShouldLogWarning() {
//        // Arrange
//        when(userRepository.findById(999L)).thenReturn(Optional.empty());
//
//        // Assert
//        verify(userRepository, times(1)).findById(999L);
//        // Проверяем что исключение не брошено - просто логируется предупреждение
//    }
//
//    @Test
//    void updateUser_ValidData_ShouldReturnUpdatedProfile() {
//        // Arrange
//        when(userRepository.findByLogin("testuser")).thenReturn(Optional.of(user));
//        when(rangeRepository.findByUser(user)).thenReturn(range);
//        when(autoPortraitRepository.findByUser(user)).thenReturn(portrait);
//        when(userMapper.buildUserProfileDto(user, portrait, "currentUser")).thenReturn(userProfileDto);
//
//        // Act
//        UserProfileDto result = userService.updateUser(userUpdDto, "currentUser");
//
//        // Assert
//        assertNotNull(result);
////        verify(userMapper, times(1)).updateUserFromDto(userUpdDto, user);
//        verify(userMapper, times(1)).buildUserProfileDto(user, portrait, "currentUser");
//    }
//
//    @Test
//    void updateUser_UserNotExists_ShouldThrowException() {
//        // Arrange
//        UserUpdDto nonExistentUserDto = new UserUpdDto()
//                .setLogin("nonexistent")
//                .setName("Non Existent")
//                .setStatus("Статус пользователя...");
//
//        when(userRepository.findByLogin("nonexistent")).thenReturn(Optional.empty());
//
//        // Act & Assert
//        assertThrows(NoSuchElementException.class, () -> {
//            userService.updateUser(nonExistentUserDto, "currentUser");
//        });
//
//        verify(userRepository, times(1)).findByLogin("nonexistent");
//    }
//
//    @Test
//    void buildUserProfileDto_UserExists_ShouldReturnProfile() {
//        // Arrange
//        when(userRepository.findByLogin("testuser")).thenReturn(Optional.of(user));
//        when(autoPortraitRepository.findByUser(user)).thenReturn(portrait);
//        when(userMapper.buildUserProfileDto(user, portrait, "viewer")).thenReturn(userProfileDto);
//
//        // Act
//        UserProfileDto result = userService.buildUserProfileDto("testuser", "viewer");
//
//        // Assert
//        assertNotNull(result);
//        verify(userRepository, times(1)).findByLogin("testuser");
//        verify(autoPortraitRepository, times(1)).findByUser(user);
//        verify(userMapper, times(1)).buildUserProfileDto(user, portrait, "viewer");
//    }
//
//    @Test
//    void buildUserProfileDto_UserNotExists_ShouldThrowException() {
//        // Arrange
//        when(userRepository.findByLogin("nonexistent")).thenReturn(Optional.empty());
//
//        // Act & Assert
//        assertThrows(NoSuchElementException.class, () -> {
//            userService.buildUserProfileDto("nonexistent", "viewer");
//        });
//    }
//
//    @Test
//    void getUserEntity_UserExists_ShouldReturnUser() {
//        // Arrange
//        when(userRepository.findByLogin("testuser")).thenReturn(Optional.of(user));
//
//        // Act
//        User result = userService.getUserEntity("testuser");
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(user, result);
//        verify(userRepository, times(1)).findByLogin("testuser");
//    }
//
//    @Test
//    void getUserEntity_UserNotExists_ShouldThrowException() {
//        // Arrange
//        when(userRepository.findByLogin("nonexistent")).thenReturn(Optional.empty());
//
//        // Act & Assert
//        assertThrows(NoSuchElementException.class, () -> {
//            userService.getUserEntity("nonexistent");
//        });
//    }
//
//    @Test
//    void getUser_UserExists_ShouldReturnUser() {
//        // Arrange
//        when(userRepository.findByLogin("testuser")).thenReturn(Optional.of(user));
//
//        // Act
//        User result = userService.getUserEntity("testuser"); // Используем публичный метод
//
//        // Assert
//        assertNotNull(result);
//        assertEquals(user, result);
//    }
//
//    @Test
//    void getUser_UserNotExists_ShouldThrowNoSuchElementException() {
//        // Arrange
//        when(userRepository.findByLogin("nonexistent")).thenReturn(Optional.empty());
//
//        // Act & Assert
//        NoSuchElementException exception = assertThrows(NoSuchElementException.class, () -> {
//            userService.getUserEntity("nonexistent");
//        });
//
//        assertEquals("Не могу найти пользователя с login nonexistent", exception.getMessage());
//    }
//
//    @Test
//    void findByLogin_NullLogin_ShouldReturnEmpty() {
//        // Act
//        Optional<User> result = userService.findByLogin(null);
//
//        // Assert
//        assertFalse(result.isPresent());
//        verify(userRepository, times(1)).findByLogin(null);
//    }
//
//    @Test
//    void findByEmail_EmptyEmail_ShouldReturnEmpty() {
//        // Arrange
//        when(userRepository.findByEmail("")).thenReturn(Optional.empty());
//
//        // Act
//        Optional<User> result = userService.findByEmail("");
//
//        // Assert
//        assertFalse(result.isPresent());
//        verify(userRepository, times(1)).findByEmail("");
//    }
//
//    @Test
//    void buildUserEntityDto_NullLogin_ShouldReturnNull() {
//        // Arrange
//        when(userRepository.findByLogin(null)).thenReturn(Optional.empty());
//
//        // Act
//        UserEntityDto result = userService.buildUserEntityDto(null);
//
//        // Assert
//        assertNull(result);
//    }
//
//    @Test
//    void updLastActive_NullUserId_ShouldHandleGracefully() {
//        // Arrange
//        when(userRepository.findById(null)).thenReturn(Optional.empty());
//
//        // Assert
//        verify(userRepository, times(1)).findById(null);
//    }
//}