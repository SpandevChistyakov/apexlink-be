package com.spandev.dating.service.iface;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.entity.City;

import java.util.List;

public interface CityService {

    List<CityDto> findCitiesBySubStringFromCache(String subString);

    List<CityDto> getCitiesBySubstring(String subString);

    List<String> findCityNamesByIdsIn(List<Long> cityIds);

    String findCityNameById(Long cityId);

    City findCityById(Long cityId);

    List<City> findCitiesByIdsIn(List<Long> cityIds);
}
