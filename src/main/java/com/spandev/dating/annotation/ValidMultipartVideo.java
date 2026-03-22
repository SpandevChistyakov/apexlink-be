package com.spandev.dating.annotation;

import com.spandev.dating.validator.MultipartVideoValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MultipartVideoValidator.class)
@Documented
public @interface ValidMultipartVideo {

    String message() default "Некорректный файл";

    long maxSize() default 1024 * 1024 * 100; // 100MB

    String[] allowedTypes() default {
            "video/mp4",
            "video/avi",
            "video/mpeg",
            "video/quicktime",
            "video/x-msvideo",
            "video/x-m4v",
            "video/x-matroska"};

    String[] allowedExtensions() default {"mp4", "avi", "mpeg", "mov", "m4v", "mkv", "quicktime"};

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
