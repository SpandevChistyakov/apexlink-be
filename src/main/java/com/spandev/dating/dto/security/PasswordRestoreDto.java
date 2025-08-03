package com.spandev.dating.dto.security;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class PasswordRestoreDto {

    private String email;

    private int token;

    private long timeMark;
}
