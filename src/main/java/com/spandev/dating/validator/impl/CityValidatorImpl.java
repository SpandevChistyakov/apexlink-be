package com.spandev.dating.validator.impl;

import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.entity.City;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.validator.iface.CityValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CityValidatorImpl implements CityValidator {

    private final CityRepository cityRepository;

    @Override
    @Cacheable(value = "cities", key = "#userRegDto.cityId")
    public boolean validateCity(UserRegDto userRegDto) {

        if (userRegDto.getCityId() == null) {

            log.warn("CityId не может быть null");
            return false;
        }

        Optional<City> mbCity = cityRepository.findById(userRegDto.getCityId());

        if (mbCity.isEmpty()) {

            log.info("Невалидный идентификатор города {}", userRegDto.getCityId());
        }

        return mbCity.isPresent();
    }

}
