package com.spandev.dating.service.impl;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.entity.City;
import com.spandev.dating.mapper.CityMapper;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.service.iface.CityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;

    private final CityMapper cityMapper;

    @Override
    @Cacheable("cities")
    public List<CityDto> findCitiesBySubString(String subString) {

        if (subString == null || subString.trim().isEmpty() || subString.length() > 50) {
            return Collections.emptyList();
        }

        // Разрешаем русские буквы, пробелы, дефисы и букву ё
        if (!subString.matches("^[а-яА-ЯёЁ\\s\\-]+$")) {
            return Collections.emptyList();
        }

        log.info("Поиск городов по подстроке: {}", subString);

        while (subString.contains("  ")) {

            subString = subString.replace("  ", " ");
        }

        List<City> res = cityRepository.findByNameContainingIgnoreCase(subString.trim());

        log.info("Найдено городов: {}", res.size());

        return mapToCityDto(res);
    }

    private List<CityDto> mapToCityDto(List<City> cities) {

        List<CityDto> list = new ArrayList<>();

        for (City c : cities) {

            list.add(cityMapper.cityToCityDto(c));
        }

        return list;
    }
}
