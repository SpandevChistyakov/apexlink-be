//package com.spandev.dating.annotation;
//
//import com.spandev.dating.validator.MultipartFileValidator;
//import jakarta.validation.Constraint;
//import jakarta.validation.Payload;
//
//import java.lang.annotation.*;
//
//@Target({ElementType.FIELD, ElementType.PARAMETER})
//@Retention(RetentionPolicy.RUNTIME)
//@Constraint(validatedBy = MultipartFileValidator.class)
//@Documented
//public @interface ValidMultipartFile {
//
//    String message() default "Некорректный файл";
//
//    long maxSize() default 1024 * 1024 * 10; // 10MB
//
//    String[] allowedTypes() default {
//            "image/jpeg", "image/png", "image/webp"
//    };
//
//    String[] allowedExtensions() default {
//            "jpg", "jpeg", "png", "webp"
//    };
//
//    Class<?>[] groups() default {};
//
//    Class<? extends Payload>[] payload() default {};
//}
