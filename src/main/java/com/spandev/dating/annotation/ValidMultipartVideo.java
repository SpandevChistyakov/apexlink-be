package com.spandev.dating.annotation;

import com.spandev.dating.validator.MultipartFileValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MultipartFileValidator.class)
@Documented
public @interface ValidMultipartVideo {

    String message() default "Некорректный файл";

    long maxSize() default 1024 * 1024 * 100; // 100MB

    String[] allowedTypes() default {"video/mp4", "video/avi", "video/mpeg", "video/quicktime"};

    String[] allowedExtensions() default {"mp4", "avi", "mpeg", "quicktime"};

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
