package com.spandev.dating.dto.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
public class CredentialsDto {

    private String loginOrMail;

    private String pass;
}
