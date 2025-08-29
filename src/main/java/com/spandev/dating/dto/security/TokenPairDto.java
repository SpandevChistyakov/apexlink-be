package com.spandev.dating.dto.security;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class TokenPairDto {

    private Long userId;

    private String userName;

    private String avatarDir;

    private String accessToken;

    private String refreshToken;

    private String errorMessage;
}
