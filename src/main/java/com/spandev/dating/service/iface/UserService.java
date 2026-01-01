package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.PersonalDataDto;
import com.spandev.dating.dto.user.ProfileFieldDto;
import com.spandev.dating.dto.user.ProfileVisibilitySettingsDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.User;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {

    Optional<User> findByUuidId(UUID uuid);

    Optional<User> findByEmail(String email);

    ResponseEntity<ServerResponse<UserProfileDto>> buildUserProfileDto(UUID uuid, User currentUser);

    ServerResponse<UserProfileDto> updatePersonalData(PersonalDataDto dto, User currentUser);

    void updateUserProfileStatus(List<Integer> statuses, User currentUser);

    void updVisibilitySettings(User currentUser, ProfileVisibilitySettingsDto visibilitySettingsDto);

    ServerResponse<UserProfileDto> updateMainData(UserProfileDto dto, User currentUser);

    ServerResponse<UserProfileDto> updateUserData(ProfileFieldDto data, User currentUser);
}
