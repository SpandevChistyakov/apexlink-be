package com.spandev.dating.mapper;

import com.spandev.dating.configuration.CentralMapperConfig;
import com.spandev.dating.dto.RegionDto;
import com.spandev.dating.entity.Area;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = CentralMapperConfig.class)
public interface RegionMapper {

    @Mapping(target = "name", source = ".", qualifiedByName = "mapAreaName")
    RegionDto areaToRegionDto(Area area);

    @Named("mapAreaName")
    default String mapAreaName(Area area) {

        return area.getName();
    }
}
