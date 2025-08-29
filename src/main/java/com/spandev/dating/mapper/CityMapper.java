package com.spandev.dating.mapper;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.entity.City;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

@Mapper
public interface CityMapper {

    CityMapper INSTANCE = Mappers.getMapper(CityMapper.class);

    @Mapping(target = "areaName", source = ".", qualifiedByName = "mapAreaName")
    CityDto cityToCityDto(City city);

    @Named("mapAreaName")
    default String mapAreaName(City city) {

        return city.getArea().getName();
    }
}
