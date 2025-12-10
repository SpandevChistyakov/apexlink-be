package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.*;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.Status;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {

    Optional<User> findByUuidId(UUID uuid);

    Optional<User> findByEmail(String email);

//    UserEntityDto buildUserEntityDto(UUID uuid);

//    List<UserGalleryDto> buildGalleryUsersList();

    ServerResponse<UserProfileDto> buildUserProfileDto(UUID uuid, String currentUserEmail);

    Status updatePersonalData(PersonalDataDto dto, User currentUser);

    Status updateUserProfileStatus(String status, User currentUser);

    ServerResponse<UserProfileDto> updateMainData(UserProfileDto dto, User currentUser);

    ServerResponse<UserProfileDto> updateUserData(ProfileFieldDto data, User currentUser);
}
