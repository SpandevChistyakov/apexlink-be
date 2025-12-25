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

    // ======================
    // ОШИБКИ КЛИЕНТА (4xx)
    // ======================

    // Ошибки валидации данных
    public static final Status DATA_VALIDATION_ERROR = new Status(422, "DATA_VALIDATION_ERROR");
    public static final Status DESCRIPTION_EMPTY_EXCEPTION = new Status(400, "DESCRIPTION_EMPTY_EXCEPTION");
    public static final Status DESCRIPTION_LENGTH_EXCEPTION = new Status(400, "DESCRIPTION_LENGTH_EXCEPTION");
    public static final Status DESCRIPTION_SYMBOL_EXCEPTION = new Status(400, "DESCRIPTION_SYMBOL_EXCEPTION");

    // Ошибки размера файлов (413 - Payload Too Large)
    public static final Status PAYLOAD_TOO_LARGE = new Status(413, "PAYLOAD_TOO_LARGE");

    // Ошибки аутентификации/авторизации (403)
    public static final Status ACTION_NOT_ALLOWED_EXCEPTION = new Status(403, "ACTION_NOT_ALLOWED_EXCEPTION");

    // Ресурсы не найдены (404)
    public static final Status USER_NOT_FOUND = new Status(404, "USER_NOT_FOUND");
    public static final Status USER_HAS_NO_PHOTO = new Status(404, "USER_HAS_NO_PHOTO");
    public static final Status PHOTO_NOT_FOUND_EXCEPTION = new Status(404, "PHOTO_NOT_FOUND_EXCEPTION");

    // Конфликты (409)
    public static final Status CONFLICT = new Status(409, "CONFLICT");
    public static final Status ONLY_ONE_PHOTO_EXCEPTION = new Status(409, "ONLY_ONE_PHOTO_EXCEPTION");
    public static final Status PHOTO_ALREADY_MAIN_EXCEPTION = new Status(409, "PHOTO_ALREADY_MAIN_EXCEPTION");

    // ======================
    // ОШИБКИ СЕРВЕРА (5xx)
    // ======================
    public static final Status INTERNAL_SERVER_ERROR = new Status(500, "INTERNAL_SERVER_ERROR");
    public static final Status IO_ERROR = new Status(500, "IO_ERROR");
    public static final Status DATABASE_ERROR = new Status(500, "DATABASE_ERROR");

    private int code;
    private String text;
}