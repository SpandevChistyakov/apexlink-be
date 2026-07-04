package com.spandev.dating.dto.security;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class AuthResponse {

    private Long userId;

    private String userName;

    private String thumbnailUrl;

    private String accessToken;

    private String refreshToken;

    private boolean profileBlocked;

    private Long restrictedUntil;
}
