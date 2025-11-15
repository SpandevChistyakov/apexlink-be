package com.spandev.dating.service.iface;

import com.spandev.dating.dto.user.UserEntityDto;
import com.spandev.dating.dto.user.UserGalleryDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.dto.user.UserUpdDto;
import com.spandev.dating.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {

    Optional<User> findByUuidId(UUID uuid);

    Optional<User> findByEmail(String email);

    UserEntityDto buildUserEntityDto(UUID uuid);

    List<UserGalleryDto> buildGalleryUsersList();

    UserProfileDto updateUser(UserUpdDto userUpdDto, String currentUserLogin);

    UserProfileDto buildUserProfileDto(UUID uuid, String currentUserEmail);

    User getUserEntity(UUID uuid);
}
