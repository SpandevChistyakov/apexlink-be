package com.spandev.dating.validator.impl;

import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.City;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.validator.iface.CityValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CityValidatorImpl implements CityValidator {

    private final CityRepository cityRepository;

    @Override
    @Cacheable(value = "cityValidation", key = "#userRegDto.cityId")
    public boolean validateCity(UserRegDto userRegDto) {

        return validateCity(userRegDto.getCityId());
    }

    @Override
    public boolean validateCity(Long cityId) {

        if (cityId == null) {

            log.warn("CityId не может быть null");
            return false;
        }

        Optional<City> mbCity = cityRepository.findById(cityId);

        if (mbCity.isEmpty()) {

            log.info("Невалидный идентификатор города {}", cityId);
        }

        return mbCity.isPresent();
    }

    @Override
    public boolean validateCities(List<Long> cityIds) {

        for (Long id : cityIds) {
            if (!validateCity(id)) return false;
        }

        return true;
    }

}
