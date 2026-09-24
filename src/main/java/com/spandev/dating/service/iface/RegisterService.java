package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ConfirmRegDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.user.UserRegDto;

public interface RegisterService {

    void createUser(ConfirmRegDto confirmRegDto);

    ServerResponse<String> reserveUser(UserRegDto userRegDto);

    void deleteReservedUser(UserRegDto userRegDto);
}
