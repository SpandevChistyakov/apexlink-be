package com.spandev.dating.dto;

import lombok.Getter;

import java.util.UUID;

@Getter
public class PhotoDescriptionDto {

    private UUID userUuid;

    private Long photoId;

    private String description;
}
