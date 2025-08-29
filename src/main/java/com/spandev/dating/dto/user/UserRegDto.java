package com.spandev.dating.dto.user;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class UserRegDto {

    private String gender;

    private String name;

    private String birthDate;

    private String pass;

    private int goal;

    private Long cityId;

    private String email;

    private long timeMark;
}
