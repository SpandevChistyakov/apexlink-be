package com.spandev.dating.dto.photo;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class PhotoStatusResponse {

    private Long photoId;

    private String status; // UPLOADING / UPLOADED / PROCESSING / PROCESSED / FAILED

    private String errorMessage;
}