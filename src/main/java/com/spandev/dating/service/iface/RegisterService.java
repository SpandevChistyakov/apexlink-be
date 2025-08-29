package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ConfirmRegDto;
import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.ReservedUser;
import com.spandev.dating.entity.User;
import org.springframework.http.HttpStatus;

import java.util.Optional;

public interface RegisterService {

    HttpStatus createUser(ConfirmRegDto confirmRegDto);

    Optional<User> findByEmail(String email);

    HttpStatus reserveUser(UserRegDto userRegDto);

    Optional<ReservedUser> findByReservedEmail(String email);

    HttpStatus deleteReservedUser(UserRegDto userRegDto);
}
