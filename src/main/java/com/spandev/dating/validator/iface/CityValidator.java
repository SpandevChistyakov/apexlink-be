package com.spandev.dating.validator.iface;

import com.spandev.dating.dto.user.UserRegDto;

import java.util.List;

public interface CityValidator {

    boolean validateCity(UserRegDto userRegDto);

    boolean validateCity(Long cityId);

    boolean validateCities(List<Long> cityIds);
}
