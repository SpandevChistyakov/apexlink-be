package com.spandev.dating.validator.iface;

import com.spandev.dating.dto.user.UserRegDto;

public interface NewUserValidator {

    boolean validateNewUserData(UserRegDto userRegDto);
}
