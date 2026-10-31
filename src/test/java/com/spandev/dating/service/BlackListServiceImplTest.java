package com.spandev.dating.service;

import com.spandev.dating.dto.BlackLIstDto;
import com.spandev.dating.entity.BlackList;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.events.BlockUserEvent;
import com.spandev.dating.events.UnblockUserEvent;
import com.spandev.dating.exception.user.SelfPunishException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.BlackListRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.impl.BlackListServiceImpl;
import com.spandev.dating.service.iface.UserCacheService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BlackListServiceImplTest {

    private static final UUID CURRENT_USER_UUID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID TARGET_USER_UUID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final String BLACK_LIST_PREFIX = "apex:user:black-list-as-init:";

    @Mock
    private BlackListRepository blackListRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private UserCacheService cacheService;

    @Mock
    private RecoveryStatusCache recoveryStatusCache;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private BlackListServiceImpl blackListService;

    private User currentUser;
    private User targetUser;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(blackListService, "blackListTtl", 3600L);

        currentUser = new User();
        currentUser.setId(1L);
        currentUser.setUuidId(CURRENT_USER_UUID);
        currentUser.setDeletionReason(null);

        targetUser = new User();
        targetUser.setId(2L);
        targetUser.setUuidId(TARGET_USER_UUID);
        targetUser.setDeletionReason(null);

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    /* ==================== addToBlackList ==================== */

    @Test
    void addToBlackList_shouldSaveBlockAndPublishEvent_whenUsersAreValid() {
        // given
        when(userRepository.findByUuidId(TARGET_USER_UUID)).thenReturn(Optional.of(targetUser));

        // when
        blackListService.addToBlackList(currentUser, TARGET_USER_UUID);

        // then
        ArgumentCaptor<BlackList> blackListCaptor = ArgumentCaptor.forClass(BlackList.class);
        verify(blackListRepository).save(blackListCaptor.capture());
        BlackList saved = blackListCaptor.getValue();
        assertThat(saved.getInitUser()).isEqualTo(currentUser);
        assertThat(saved.getTargetUser()).isEqualTo(targetUser);
        assertThat(saved.getCreatedAt()).isNotNull();

        verify(cacheService).deleteByKeyFromRedisTemplate(BLACK_LIST_PREFIX + CURRENT_USER_UUID);

        ArgumentCaptor<BlockUserEvent> eventCaptor = ArgumentCaptor.forClass(BlockUserEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        BlockUserEvent event = eventCaptor.getValue();
        assertThat(event.getChatId()).isEqualTo(CURRENT_USER_UUID);
        assertThat(event.getRecipientUuid()).isEqualTo(TARGET_USER_UUID);
    }

    @Test
    void addToBlackList_shouldThrowSelfPunishException_whenBlockingHimself() {
        // given / when / then
        assertThatThrownBy(() -> blackListService.addToBlackList(currentUser, CURRENT_USER_UUID))
                .isInstanceOf(SelfPunishException.class);

        verifyNoInteractions(blackListRepository);
        verifyNoInteractions(cacheService);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void addToBlackList_shouldThrowUserNotFoundException_whenTargetUserDoesNotExist() {
        // given
        when(userRepository.findByUuidId(TARGET_USER_UUID)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> blackListService.addToBlackList(currentUser, TARGET_USER_UUID))
                .isInstanceOf(UserNotFoundException.class);

        verify(blackListRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    /* ==================== removeFromBlackList ==================== */

    @Test
    void removeFromBlackList_shouldDeleteAndPublishEvent_whenTargetExists() {
        // given
        when(userRepository.findByUuidId(TARGET_USER_UUID)).thenReturn(Optional.of(targetUser));
        when(blackListRepository.findByInitUserAndTargetUser(currentUser, targetUser))
                .thenReturn(Optional.empty());
        when(blackListRepository.findByInitUserAndTargetUser(targetUser, currentUser))
                .thenReturn(Optional.empty());
        // Cache returns empty -> not blocked
        when(valueOperations.get(BLACK_LIST_PREFIX + CURRENT_USER_UUID)).thenReturn("");
        when(valueOperations.get(BLACK_LIST_PREFIX + TARGET_USER_UUID)).thenReturn("");

        // when
        boolean result = blackListService.removeFromBlackList(currentUser, TARGET_USER_UUID);

        // then
        verify(blackListRepository).deleteByInitUserAndTargetUser(currentUser, targetUser);
        verify(cacheService).deleteByKeyFromRedisTemplate(BLACK_LIST_PREFIX + CURRENT_USER_UUID);

        ArgumentCaptor<UnblockUserEvent> eventCaptor = ArgumentCaptor.forClass(UnblockUserEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        UnblockUserEvent event = eventCaptor.getValue();
        assertThat(event.getChatId()).isEqualTo(CURRENT_USER_UUID);
        assertThat(event.getRecipientUuid()).isEqualTo(TARGET_USER_UUID);
        assertThat(event.isUserDeleted()).isFalse(); // currentUser has no deletionReason

        assertThat(result).isFalse();
    }

    @Test
    void removeFromBlackList_shouldReturnTrue_whenTargetHasDeletedAccount() {
        // given
        User deletedUser = new User();
        deletedUser.setId(3L);
        deletedUser.setUuidId(TARGET_USER_UUID);
        deletedUser.setDeletionReason(DeletionReason.USER_REQUEST);

        when(userRepository.findByUuidId(TARGET_USER_UUID)).thenReturn(Optional.of(deletedUser));
        when(blackListRepository.findByInitUserAndTargetUser(currentUser, deletedUser))
                .thenReturn(Optional.empty());
        when(blackListRepository.findByInitUserAndTargetUser(deletedUser, currentUser))
                .thenReturn(Optional.empty());
        when(valueOperations.get(BLACK_LIST_PREFIX + CURRENT_USER_UUID)).thenReturn("");
        when(valueOperations.get(BLACK_LIST_PREFIX + TARGET_USER_UUID)).thenReturn("");

        // when
        boolean result = blackListService.removeFromBlackList(currentUser, TARGET_USER_UUID);

        // then
        assertThat(result).isTrue(); // forgivenUser.getDeletionReason() != null

        ArgumentCaptor<UnblockUserEvent> eventCaptor = ArgumentCaptor.forClass(UnblockUserEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().isUserDeleted()).isFalse(); // currentUser.getDeletionReason() == null
    }

    @Test
    void removeFromBlackList_shouldReturnTrue_whenTargetBlockedCurrentUser() {
        // given
        when(userRepository.findByUuidId(TARGET_USER_UUID)).thenReturn(Optional.of(targetUser));
        when(blackListRepository.findByInitUserAndTargetUser(currentUser, targetUser))
                .thenReturn(Optional.empty());
        // Target's black list contains current user -> target blocked current user
        when(valueOperations.get(BLACK_LIST_PREFIX + CURRENT_USER_UUID)).thenReturn("");
        when(valueOperations.get(BLACK_LIST_PREFIX + TARGET_USER_UUID)).thenReturn(CURRENT_USER_UUID.toString());

        // when
        boolean result = blackListService.removeFromBlackList(currentUser, TARGET_USER_UUID);

        // then
        assertThat(result).isTrue(); // blDto.isHeBlockedMe() == true
    }

    @Test
    void removeFromBlackList_shouldThrowUserNotFoundException_whenTargetDoesNotExist() {
        // given
        when(userRepository.findByUuidId(TARGET_USER_UUID)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> blackListService.removeFromBlackList(currentUser, TARGET_USER_UUID))
                .isInstanceOf(UserNotFoundException.class);

        verify(blackListRepository, never()).deleteByInitUserAndTargetUser(any(), any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    /* ==================== isInBlackList ==================== */

    @Test
    void isInBlackList_shouldReturnNotBlocked_whenCheckingHimself() {
        // when
        BlackLIstDto result = blackListService.isInBlackList(currentUser, CURRENT_USER_UUID);

        // then
        assertThat(result.isIBlockedHim()).isFalse();
        assertThat(result.isHeBlockedMe()).isFalse();

        verifyNoInteractions(userRepository);
        verifyNoInteractions(blackListRepository);
        verifyNoInteractions(redisTemplate);
    }

    @Test
    void isInBlackList_shouldThrowUserNotFoundException_whenTargetDoesNotExist() {
        // given
        when(userRepository.findByUuidId(TARGET_USER_UUID)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> blackListService.isInBlackList(currentUser, TARGET_USER_UUID))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void isInBlackList_shouldUseDb_whenRecoveryInProgress() {
        // given
        when(userRepository.findByUuidId(TARGET_USER_UUID)).thenReturn(Optional.of(targetUser));
        when(recoveryStatusCache.getRecoveryStatus()).thenReturn(true);
        when(blackListRepository.findByInitUserAndTargetUser(currentUser, targetUser))
                .thenReturn(Optional.empty());
        when(blackListRepository.findByInitUserAndTargetUser(targetUser, currentUser))
                .thenReturn(Optional.empty());

        // when
        BlackLIstDto result = blackListService.isInBlackList(currentUser, TARGET_USER_UUID);

        // then
        assertThat(result.isIBlockedHim()).isFalse();
        assertThat(result.isHeBlockedMe()).isFalse();
        verify(redisTemplate, never()).opsForValue();
    }

    @Test
    void isInBlackList_shouldReadFromCache_whenRecoveryNotInProgressAndRedisAvailable() {
        // given
        when(userRepository.findByUuidId(TARGET_USER_UUID)).thenReturn(Optional.of(targetUser));
        when(recoveryStatusCache.getRecoveryStatus()).thenReturn(false);
        when(valueOperations.get(anyString())).thenReturn("");

        // when
        BlackLIstDto result = blackListService.isInBlackList(currentUser, TARGET_USER_UUID);

        // then
        assertThat(result.isIBlockedHim()).isFalse();
        assertThat(result.isHeBlockedMe()).isFalse();
        verify(valueOperations, times(2)).get(anyString());
    }

    @Test
    void isInBlackList_shouldReturnBlockedFromCache_whenCurrentUserHasTargetInCacheList() {
        // given
        when(userRepository.findByUuidId(TARGET_USER_UUID)).thenReturn(Optional.of(targetUser));
        when(recoveryStatusCache.getRecoveryStatus()).thenReturn(false);
        when(valueOperations.get(BLACK_LIST_PREFIX + CURRENT_USER_UUID))
                .thenReturn(TARGET_USER_UUID.toString());
        when(valueOperations.get(BLACK_LIST_PREFIX + TARGET_USER_UUID))
                .thenReturn("");

        // when
        BlackLIstDto result = blackListService.isInBlackList(currentUser, TARGET_USER_UUID);

        // then
        assertThat(result.isIBlockedHim()).isTrue();
        assertThat(result.isHeBlockedMe()).isFalse();
    }

    @Test
    void isInBlackList_shouldFallBackToDb_whenRedisThrowsException() {
        // given
        when(userRepository.findByUuidId(TARGET_USER_UUID)).thenReturn(Optional.of(targetUser));
        when(recoveryStatusCache.getRecoveryStatus()).thenReturn(false);
        when(valueOperations.get(anyString())).thenThrow(new RuntimeException("Redis down"));
        when(blackListRepository.findByInitUserAndTargetUser(currentUser, targetUser))
                .thenReturn(Optional.empty());
        when(blackListRepository.findByInitUserAndTargetUser(targetUser, currentUser))
                .thenReturn(Optional.empty());

        // when
        BlackLIstDto result = blackListService.isInBlackList(currentUser, TARGET_USER_UUID);

        // then
        assertThat(result.isIBlockedHim()).isFalse();
        assertThat(result.isHeBlockedMe()).isFalse();
        verify(blackListRepository).findByInitUserAndTargetUser(currentUser, targetUser);
        verify(blackListRepository).findByInitUserAndTargetUser(targetUser, currentUser);
    }
}
