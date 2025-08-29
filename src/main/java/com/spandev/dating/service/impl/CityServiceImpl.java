package com.spandev.dating.service.impl;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.entity.City;
import com.spandev.dating.mapper.CityMapper;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.service.iface.CityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;

    @Override
    public List<CityDto> findCitiesBySubString(String subString) {

        log.info("Хочу получить список городов по подстроке: {}", subString);

        List<City> res = cityRepository.findByNameContainingIgnoreCase(subString);

        log.info("УСПЕШНО! Список получил. Количество: {}", res.size());

        return mapToCityDto(res);
    }

    private List<CityDto> mapToCityDto(List<City> cities) {

        List<CityDto> list = new ArrayList<>();

        for (City c : cities) {

            list.add(CityMapper.INSTANCE.cityToCityDto(c));
        }

        return list;
    }
}
