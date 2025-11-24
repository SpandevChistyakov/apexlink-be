package com.spandev.dating.dto.user;

import com.spandev.dating.entity.City;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class PersonalDataDto {

    private UUID uuid;

    private String name;

    private int gender;

    private LocalDate birthDate;

    private City mainCity;

    private List<City> secondaryCities;
}
