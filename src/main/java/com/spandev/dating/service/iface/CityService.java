package com.spandev.dating.service.iface;

import com.spandev.dating.entity.City;

import java.util.List;
import java.util.Optional;

public interface CityService {

    Optional<List<City>> findCitiesBySubString(String subString);
}
