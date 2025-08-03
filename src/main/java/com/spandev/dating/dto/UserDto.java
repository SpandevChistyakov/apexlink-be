package com.spandev.dating.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.sql.Date;

@Getter
@Setter
@Accessors(chain = true)
public class UserDto {

    private String gender;

    private String name;

    private String birthDate;

    private String pass;

    private int goal;

    private Long cityId;

    private String email;

    private long timeMark;
}
