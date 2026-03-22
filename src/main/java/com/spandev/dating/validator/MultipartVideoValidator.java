package com.spandev.dating.validator;

import com.spandev.dating.annotation.ValidMultipartVideo;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

public class MultipartVideoValidator implements ConstraintValidator<ValidMultipartVideo, MultipartFile> {

    private long maxSize;
    private String[] allowedTypes;
    private String[] allowedExtensions;

    @Override
    public void initialize(ValidMultipartVideo constraintAnnotation) {
        this.maxSize = constraintAnnotation.maxSize();
        this.allowedTypes = constraintAnnotation.allowedTypes();
        this.allowedExtensions = constraintAnnotation.allowedExtensions();
    }

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
        // Если файл пустой — пропускаем (проверит @NotNull)
        if (file == null || file.isEmpty()) {
            return true;
        }

        // 1. Проверяем размер
        if (file.getSize() > maxSize) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Размер видео не должен превышать " + (maxSize / 1024 / 1024) + "MB"
            ).addConstraintViolation();
            return false;
        }

        // 2. Проверяем, что это вообще видео
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("video/")) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Файл должен быть видео")
                    .addConstraintViolation();
            return false;
        }

        // 3. Проверяем MIME тип
        boolean validType = false;
        for (String allowed : allowedTypes) {
            if (contentType.equalsIgnoreCase(allowed)) {
                validType = true;
                break;
            }
        }

        if (!validType) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Неподдерживаемый формат видео. Допустимы: " + String.join(", ", allowedTypes)
            ).addConstraintViolation();
            return false;
        }

        // 4. Проверяем расширение
        String filename = file.getOriginalFilename();
        if (filename != null && filename.contains(".")) {
            String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
            boolean validExtension = false;

            for (String allowed : allowedExtensions) {
                if (extension.equals(allowed.toLowerCase())) {
                    validExtension = true;
                    break;
                }
            }

            if (!validExtension) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                        "Недопустимое расширение. Допустимы: " + String.join(", ", allowedExtensions)
                ).addConstraintViolation();
                return false;
            }
        }

        return true;
    }
}