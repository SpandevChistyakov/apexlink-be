package com.spandev.dating.dto;

import lombok.Getter;

@Getter
public class ChangeEmailRequestDto {

    private String newEmail;

    private String pass;

    private String confirmationCode;

    private String changeEmailToken;
}
