package com.spandev.dating.dto.user;

import lombok.Getter;

@Getter
public class ProfileVisibilitySettingsDto {

    private Boolean incognito;

    private Boolean hideFromUnregistered;

    private Boolean hideFromUnverified;

    private Boolean respectMyAgeRange;
}
