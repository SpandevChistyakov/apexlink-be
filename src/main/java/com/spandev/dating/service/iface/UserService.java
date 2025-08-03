package com.spandev.dating.service.iface;

import com.spandev.dating.dto.UserEntityDto;
import com.spandev.dating.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

public interface UserService {

    Optional<User> findByLogin(String login);

    Optional<User> findByEmail(String email);

    UserEntityDto buildUserEntityDto(String login);
}
