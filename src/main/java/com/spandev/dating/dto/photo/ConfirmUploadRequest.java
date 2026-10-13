package com.spandev.dating.dto.photo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ConfirmUploadRequest {

    @NotNull
    private Long photoId;

    // Лицо на фото, нормализованные координаты 0..1
    private FaceBoxDto faceBox;
}