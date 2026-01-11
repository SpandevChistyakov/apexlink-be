package com.spandev.dating.dto.security;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangePassDto {

    private String currentPassword;

    private String newPassword;

    private String token;
}
