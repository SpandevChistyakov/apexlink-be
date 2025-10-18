package com.spandev.dating.dto.user;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.Date;

@Getter
@Setter
@Accessors(chain = true)
public class UserRegDto {

    private String gender;

    private String login;

    private String name;

    private String birthDate;

    private String pass;

    private String goal;

    private Long cityId;

    private String email;

    private long timeMark;
}
