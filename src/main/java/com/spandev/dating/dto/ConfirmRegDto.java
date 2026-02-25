package com.spandev.dating.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class ConfirmRegDto {

    private String email;

    private String token;

    private long timeMark;
}
