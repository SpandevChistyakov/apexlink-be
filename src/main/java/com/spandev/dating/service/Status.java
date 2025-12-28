package com.spandev.dating.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
public class Status {

    // ======================
    // УСПЕШНЫЕ ОТВЕТЫ (2xx)
    // ======================
    public static final Status SUCCESS = new Status(200, "SUCCESS");
    public static final Status PORTRAIT_UPDATED = new Status(200, "PORTRAIT_UPDATED");
    public static final Status VIDEO_UPLOADED = new Status(200, "VIDEO_UPLOADED");
    public static final Status PHOTO_UPLOADED = new Status(200, "PHOTO_UPLOADED");

    // ======================
    // ОШИБКИ КЛИЕНТА (4xx)
    // ======================

    // Ошибки валидации данных (400)
    public static final Status BAD_REQUEST = new Status(400, "BAD_REQUEST");
    public static final Status INVALID_VIDEO = new Status(400, "INVALID_VIDEO");
    public static final Status VIDEO_DURATION_EXCEEDED = new Status(400, "VIDEO_DURATION_EXCEEDED");
    public static final Status INVALID_VIDEO_FORMAT = new Status(400, "INVALID_VIDEO_FORMAT");
    public static final Status INVALID_FILE_TYPE = new Status(400, "INVALID_FILE_TYPE");
    public static final Status INVALID_FILE_SIZE = new Status(400, "INVALID_FILE_SIZE");

    public static final Status DESCRIPTION_EMPTY_EXCEPTION = new Status(400, "DESCRIPTION_EMPTY_EXCEPTION");
    public static final Status DESCRIPTION_LENGTH_EXCEPTION = new Status(400, "DESCRIPTION_LENGTH_EXCEPTION");
    public static final Status DESCRIPTION_SYMBOL_EXCEPTION = new Status(400, "DESCRIPTION_SYMBOL_EXCEPTION");
    public static final Status DATA_VALIDATION_ERROR = new Status(422, "DATA_VALIDATION_ERROR");

    // Ошибки размера файлов (413)
    public static final Status FILE_SIZE_EXCEEDED = new Status(413, "FILE_SIZE_EXCEEDED");
    public static final Status VIDEO_SIZE_EXCEEDED = new Status(413, "VIDEO_SIZE_EXCEEDED");
    public static final Status PHOTO_SIZE_EXCEEDED = new Status(413, "PHOTO_SIZE_EXCEEDED");

    // Ошибки аутентификации/авторизации (401, 403)
    public static final Status UNAUTHORIZED = new Status(401, "UNAUTHORIZED");
    public static final Status FORBIDDEN = new Status(403, "FORBIDDEN");
    public static final Status ACTION_NOT_ALLOWED_EXCEPTION = new Status(403, "ACTION_NOT_ALLOWED_EXCEPTION");

    // Ресурсы не найдены (404)
    public static final Status NOT_FOUND = new Status(404, "NOT_FOUND");
    public static final Status USER_NOT_FOUND = new Status(404, "USER_NOT_FOUND");
    public static final Status USER_HAS_NO_PHOTO = new Status(404, "USER_HAS_NO_PHOTO");
    public static final Status PHOTO_NOT_FOUND_EXCEPTION = new Status(404, "PHOTO_NOT_FOUND_EXCEPTION");
    public static final Status VIDEO_NOT_FOUND = new Status(404, "VIDEO_NOT_FOUND");

    // Конфликты (409)
    public static final Status CONFLICT = new Status(409, "CONFLICT");
    public static final Status VIDEO_ALREADY_EXISTS = new Status(409, "VIDEO_ALREADY_EXISTS");
    public static final Status ONLY_ONE_PHOTO_EXCEPTION = new Status(409, "ONLY_ONE_PHOTO_EXCEPTION");
    public static final Status PHOTO_ALREADY_MAIN_EXCEPTION = new Status(409, "PHOTO_ALREADY_MAIN_EXCEPTION");
    public static final Status DUPLICATE_FILE = new Status(409, "DUPLICATE_FILE");

    // Ошибки обработки файлов
    public static final Status FILE_PROCESSING_ERROR = new Status(400, "FILE_PROCESSING_ERROR");
    public static final Status FILE_CORRUPTED = new Status(400, "FILE_CORRUPTED");
    public static final Status FILE_READ_ERROR = new Status(400, "FILE_READ_ERROR");
    public static final Status NO_SUCH_ALGORITHM_EXCEPTION = new Status(400, "NO_SUCH_ALGORITHM_EXCEPTION");

    // ======================
    // ОШИБКИ СЕРВЕРА (5xx)
    // ======================
    public static final Status INTERNAL_SERVER_ERROR = new Status(500, "INTERNAL_SERVER_ERROR");
    public static final Status IO_ERROR = new Status(500, "IO_ERROR");
    public static final Status DATABASE_ERROR = new Status(500, "DATABASE_ERROR");
    public static final Status EXTERNAL_SERVICE_ERROR = new Status(500, "EXTERNAL_SERVICE_ERROR");
    public static final Status STORAGE_ERROR = new Status(500, "STORAGE_ERROR");

    private int code;
    private String text;

    // Метод для проверки успешного статуса
    public boolean isSuccess() {
        return code >= 200 && code < 300;
    }

    // Метод для проверки ошибки клиента
    public boolean isClientError() {
        return code >= 400 && code < 500;
    }

    // Метод для проверки ошибки сервера
    public boolean isServerError() {
        return code >= 500;
    }
}