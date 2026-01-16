package com.spandev.dating.dto.user;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class UserRegDto {

    private int gender;

    private UUID uuidId;

    private String name;

    private LocalDate birthDate;

    private String passwordHash;

    private int goal;

    private Long cityId;

    private String email;

    private long timeMark;
}
