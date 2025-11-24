package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ConfirmRegDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.ReservedUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.Status;
import org.springframework.http.HttpStatus;

import java.util.Optional;

public interface RegisterService {

    HttpStatus createUser(ConfirmRegDto confirmRegDto);

    Optional<User> findByEmail(String email);

    ServerResponse<Status> reserveUser(UserRegDto userRegDto);

    Optional<ReservedUser> findByReservedEmail(String email);

    HttpStatus deleteReservedUser(UserRegDto userRegDto);
}
