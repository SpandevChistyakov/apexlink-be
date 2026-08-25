package com.spandev.dating.dto.user;

import lombok.Getter;

@Getter
public class NotificationPoliciesDto {

    private Boolean notifyMessages;

    private Boolean notifyGuests;

    private Boolean notifyGifts;

    private Boolean notifySupport;

    private Boolean notifySystem;
}
