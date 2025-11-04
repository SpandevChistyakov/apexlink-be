package com.spandev.dating.service.iface;

import com.spandev.dating.dto.RegionDto;

import java.util.List;

public interface RegionService {

    List<RegionDto> findRegionsBySubString(String subString);
}
