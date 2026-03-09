package com.spandev.dating.service.kafka.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class ViewProfileNotificationDto {

    private UUID viewerUuid;

    private Long viewerId;

    private UUID profileOwnerUuid;

    private Long profileOwnerId;
}
