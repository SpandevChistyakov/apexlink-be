package com.spandev.dating.service.iface;

import com.spandev.dating.entity.City;
import com.spandev.dating.repository.CityRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class CityCache {

    private final Map<Integer, String> cities = new ConcurrentHashMap<>();

    private final CityRepository cityRepository;

    @PostConstruct
    public void init() {

        List<City> allCities = cityRepository.findAll();
        allCities.forEach(city ->
                cities.put(Math.toIntExact(city.getId()), city.getName())
        );
        log.info("Loaded {} cities into cache", cities.size());
    }

    public String getCityName(Integer cityId) {

        return cities.get(cityId);
    }

    public Map<Integer, String> getAllCities() {

        return new HashMap<>(cities);
    }
}
