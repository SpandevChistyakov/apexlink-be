package com.spandev.dating.mapper;

import com.spandev.dating.dto.RegionDto;
import com.spandev.dating.entity.Area;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import static com.spandev.dating.constant.Constants.SPRING;

@Mapper(componentModel = SPRING)
public interface RegionMapper {

    @Mapping(target = "name", source = ".", qualifiedByName = "mapAreaName")
    RegionDto areaToRegionDto(Area area);

    @Named("mapAreaName")
    default String mapAreaName(Area area) {

        return area.getName();
    }
}
