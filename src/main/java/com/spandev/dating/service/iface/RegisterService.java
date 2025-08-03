package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ConfirmRegDto;
import com.spandev.dating.dto.UserDto;
import com.spandev.dating.entity.ReservedUser;
import com.spandev.dating.entity.User;
import org.springframework.http.HttpStatus;

import java.util.Optional;

public interface RegisterService {

    HttpStatus createUser(ConfirmRegDto confirmRegDto);

    Optional<User> findByEmail(String email);

    HttpStatus reserveUser(UserDto userDto);

    Optional<ReservedUser> findByReservedEmail(String email);

    HttpStatus deleteReservedUser(UserDto userDto);
}
