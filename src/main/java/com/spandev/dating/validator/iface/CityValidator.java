package com.spandev.dating.validator.iface;

import com.spandev.dating.dto.user.UserRegDto;

public interface CityValidator {

    boolean validateCity(UserRegDto userRegDto);
}
