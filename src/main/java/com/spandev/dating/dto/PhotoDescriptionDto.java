package com.spandev.dating.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class PhotoDescriptionDto {

    private UUID userUuid;

    private Long photoId;

    private String description;

    private String descModerationStatus;

    private String appealAllowed;
}
