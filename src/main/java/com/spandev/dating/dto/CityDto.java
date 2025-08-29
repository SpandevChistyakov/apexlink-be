package com.spandev.dating.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class CityDto {

    private Long id;

    private String name;

    private String areaName;
}
