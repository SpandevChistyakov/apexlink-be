package com.spandev.dating.scheduler.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class DeleteLikesDto {

    private UUID fromUserUuid;

    private UUID toUserUuid;
}
