package com.spandev.dating.scheduler.dto;

import lombok.Getter;

import java.util.UUID;

@Getter
public class DeleteLikesDto {

    private UUID fromUserUuid;

    private UUID toUserUuid;
}
