package com.spandev.dating.dto.photo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PresignedUploadRequest {

    @NotBlank
    @Size(max = 255)
    private String fileName;

    @NotBlank
    private String fileType;   // image/jpeg, image/png, image/webp

    @NotNull
    @Positive
    private Long fileSize;

    @NotBlank
    private String photoType;  // пока только "gallery"

    @Size(max = 50)
    private String description;
}