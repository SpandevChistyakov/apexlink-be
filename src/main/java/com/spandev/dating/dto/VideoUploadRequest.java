package com.spandev.dating.dto;

import com.spandev.dating.annotation.ValidMultipartVideo;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class VideoUploadRequest {

    @NotNull(message = "Файл обязателен")
    @ValidMultipartVideo(
            maxSize = 1024 * 1024 * 100, // 100mb
            allowedTypes = {"video/mp4", "video/avi", "video/mpeg", "video/quicktime"},
            allowedExtensions = {"mp4", "avi", "mpeg", "quicktime"}
    )
    private MultipartFile userVideo;

    private int answerType;
}
