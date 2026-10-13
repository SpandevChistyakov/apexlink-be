package com.spandev.dating.dto.photo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class PresignedUploadResponse {

    private Long photoId;

    private String uploadUrl;

    private String s3Key;   // папка rootDir/photoId
}