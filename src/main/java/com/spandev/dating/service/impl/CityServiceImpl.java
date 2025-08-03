package com.spandev.dating.service.impl;

import com.spandev.dating.entity.City;
import com.spandev.dating.repository.CityRepository;
import com.spandev.dating.service.iface.CityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;

    @Override
    public Optional<List<City>> findCitiesBySubString(String subString) {

        log.info("Хочу получить список городов по подстроке: {}", subString);

        Optional<List<City>> res = cityRepository.findByNameContainingIgnoreCase(subString);

        log.info("УСПЕШНО! Список получил. Количество: {}", res.map(List::size).orElse(0));

        return res;
    }
}
