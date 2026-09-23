package com.spandev.dating.dto.user;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;

@Getter
@Setter
@Accessors(chain = true)
public class UserSessionDto {

    private Long id;

    private Instant createdAt;

    private String browser;

    private String browserVersion;

    private String countryCode;

    private String city;

    private String ipAddress;

    private String deviceType;

    private String os;

    private boolean currentSession;
}
