package com.spandev.dating.dto.photo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class PhotoProcessedEventDto {

    private Long photoId;

    private Long userId;

    private String userUuid;

    private String s3Key;

    private String extension;

    private boolean success;

    private String errorMessage;
}