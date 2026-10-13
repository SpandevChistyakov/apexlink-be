//package com.spandev.dating.dto;
//
//import com.spandev.dating.annotation.ValidMultipartFile;
//import jakarta.validation.constraints.NotNull;
//import jakarta.validation.constraints.Size;
//import lombok.Data;
//import org.springframework.web.multipart.MultipartFile;
//
//@Data
//public class FileUploadRequest {
//
//    @NotNull(message = "Файл обязателен")
//    @ValidMultipartFile(
//            maxSize = 10485760, // 10mb
//            allowedTypes = {"image/jpeg", "image/png", "image/webp"},
//            allowedExtensions = {"jpg", "jpeg", "png", "webp"}
//    )
//    private MultipartFile userPic;
//
//    private String cropInfo;
//
//    private String dir;
//
//    @Size(max = 50, message = "Описание не может превышать 50 символов")
//    private String description;
//}
