//package com.spandev.dating.validator;
//
//import com.spandev.dating.annotation.ValidMultipartFile;
//import jakarta.validation.ConstraintValidator;
//import jakarta.validation.ConstraintValidatorContext;
//import org.springframework.web.multipart.MultipartFile;
//
//public class MultipartFileValidator implements ConstraintValidator<ValidMultipartFile, MultipartFile> {
//
//    private long maxSize;
//    private String[] allowedTypes;
//    private String[] allowedExtensions;
//
//    @Override
//    public void initialize(ValidMultipartFile constraintAnnotation) {
//        this.maxSize = constraintAnnotation.maxSize();
//        this.allowedTypes = constraintAnnotation.allowedTypes();
//        this.allowedExtensions = constraintAnnotation.allowedExtensions();
//    }
//
//    @Override
//    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
//        // Если файл null, валидация будет через @NotNull
//        if (file == null || file.isEmpty()) {
//            return true;
//        }
//
//        // Проверка размера
//        if (file.getSize() > maxSize) {
//            context.disableDefaultConstraintViolation();
//            context.buildConstraintViolationWithTemplate(
//                            String.format("Размер файла не должен превышать %.2fMB",
//                                    maxSize / (1024.0 * 1024.0)))
//                    .addConstraintViolation();
//            return false;
//        }
//
//        // Проверка MIME типа
//        String contentType = file.getContentType();
//        boolean validType = false;
//
//        if (contentType != null) {
//            for (String allowedType : allowedTypes) {
//                if (contentType.equalsIgnoreCase(allowedType)) {
//                    validType = true;
//                    break;
//                }
//            }
//        }
//
//        if (!validType && contentType != null) {
//            context.disableDefaultConstraintViolation();
//            context.buildConstraintViolationWithTemplate(
//                            "Неподдерживаемый формат файла. Допустимы: " +
//                                    String.join(", ", allowedTypes))
//                    .addConstraintViolation();
//            return false;
//        }
//
//        // Проверка расширения
//        String originalFilename = file.getOriginalFilename();
//        if (originalFilename != null && !originalFilename.isEmpty()) {
//            String extension = getFileExtension(originalFilename).toLowerCase();
//            boolean validExtension = false;
//
//            for (String allowedExtension : allowedExtensions) {
//                if (extension.equals(allowedExtension.toLowerCase())) {
//                    validExtension = true;
//                    break;
//                }
//            }
//
//            if (!validExtension) {
//                context.disableDefaultConstraintViolation();
//                context.buildConstraintViolationWithTemplate(
//                                "Недопустимое расширение файла. Допустимы: " +
//                                        String.join(", ", allowedExtensions))
//                        .addConstraintViolation();
//                return false;
//            }
//        }
//
//        return true;
//    }
//
//    private String getFileExtension(String filename) {
//        int lastDotIndex = filename.lastIndexOf('.');
//        if (lastDotIndex == -1 || lastDotIndex == filename.length() - 1) {
//            return "";
//        }
//        return filename.substring(lastDotIndex + 1);
//    }
//}