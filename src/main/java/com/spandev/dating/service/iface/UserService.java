package com.spandev.dating.service.iface;

import com.spandev.dating.dto.user.UserEntityDto;
import com.spandev.dating.dto.user.UserGalleryDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.dto.user.UserUpdDto;
import com.spandev.dating.entity.User;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

public interface UserService {

    Optional<User> findByLogin(String login);

    Optional<User> findByEmail(String email);

    UserEntityDto buildUserEntityDto(String login);

    List<UserGalleryDto> buildGalleryUsersList();

    void updLastActive(Long userId);

    UserProfileDto updateUser(UserUpdDto userUpdDto, String currentUserLogin);

    UserProfileDto buildUserProfileDto(String login, String currentUserLogin);

    User getUserEntity(String login);
}
