package com.spandev.dating.dto.staffUser;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class StaffUserDto {

    // TODO проверку не делал
    private String phone;

    private String name;

    private int gender;

    private LocalDate birthDate;

    private long cityId;

    private String email;

    private String role;
}
