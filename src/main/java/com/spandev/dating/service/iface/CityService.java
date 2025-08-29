package com.spandev.dating.service.iface;

import com.spandev.dating.dto.CityDto;

import java.util.List;

public interface CityService {

    List<CityDto> findCitiesBySubString(String subString);
}
