package com.spandev.dating.dto.user;

import lombok.Getter;

@Getter
public class NotificationPoliciesDto {

    private Boolean notifyMessages;

    private Boolean notifyGuests;

    private Boolean notifyLikes;

    private Boolean notifyGifts;
}
