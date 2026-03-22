package com.spandev.dating.service.util;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
public class Status {

    private int code;
    private String action;
    private String message;

    // ======================
    // УСПЕШНЫЕ ОТВЕТЫ (2xx)
    // ======================
    public static final Status SUCCESS = new Status(200, "SUCCESS", "Операция выполнена успешно");
    public static final Status CHANGE_PASSWORD_TOKEN_VALID = new Status(200, "CHANGE_PASSWORD_TOKEN_VALID", "Токен валидный");
    public static final Status PORTRAIT_UPDATED = new Status(200, "PORTRAIT_UPDATED", "Автопортрет успешно обновлён");
    public static final Status VIDEO_UPLOADED = new Status(200, "VIDEO_UPLOADED", "Видео загружено успешно");
    public static final Status PHOTO_UPLOADED = new Status(200, "PHOTO_UPLOADED", "Фото загружено успешно");
    public static final Status EMAIL_CHANGED = new Status(200, "EMAIL_CHANGED", "Email успешно изменён");
    public static final Status EMAIL_CHANGE_CANCELED = new Status(200, "EMAIL_CHANGE_CANCELED", "Изменение Email отменено");
    public static final Status CHANGE_EMAIL_REQUEST_CREATED = new Status(201, "CHANGE_EMAIL_REQUEST_CREATED", "Запрос на изменение Email создан");
    public static final Status CHANGE_PASSWORD_REQUEST_CREATED = new Status(201, "CHANGE_PASSWORD_REQUEST_CREATED", "Запрос на изменение пароля успешно создан");
    public static final Status PASSWORD_CHANGED = new Status(200, "PASSWORD_CHANGED", "Пароль успешно изменён. Все активные сессии завершены");
    public static final Status PASSWORD_CHANGE_CANCELED = new Status(200, "PASSWORD_CHANGE_CANCELED", "Изменение пароля отменено");
    public static final Status PASSWORD_CHANGE_REQUEST_CREATED = new Status(201, "PASSWORD_CHANGE_REQUEST_CREATED", "Запрос на изменение пароля создан");

    // ======================
    // ОШИБКИ КЛИЕНТА (4xx)
    // ======================

    // Ошибки валидации данных (400)
    public static final Status BAD_REQUEST = new Status(400, "BAD_REQUEST", "Некорректный запрос");
    public static final Status UNKNOWN_EVENT_TYPE = new Status(400, "UNKNOWN_EVENT_TYPE", "Unknown event type");
    public static final Status ILLEGAL_LIKE_EXCEPTION = new Status(400, "ILLEGAL_LIKE_EXCEPTION", "Некорректное использование Like/RevokeLike");
    public static final Status INVALID_VIDEO = new Status(400, "INVALID_VIDEO", "Некорректное видео");
    public static final Status VIDEO_DURATION_EXCEEDED = new Status(400, "VIDEO_DURATION_EXCEEDED", "Длительность видео превышает допустимую");
    public static final Status INVALID_VIDEO_FORMAT = new Status(400, "INVALID_VIDEO_FORMAT", "Некорректный формат видео");
    public static final Status INVALID_FILE_TYPE = new Status(400, "INVALID_FILE_TYPE", "Некорректный тип файла");
    public static final Status INVALID_FILE_SIZE = new Status(400, "INVALID_FILE_SIZE", "Некорректный размер файла");
    public static final Status INVALID_EMAIL_EXCEPTION = new Status(400, "INVALID_EMAIL_EXCEPTION", "Невалидный Email");
    public static final Status EMAIL_ALREADY_IN_USE_EXCEPTION = new Status(400, "EMAIL_ALREADY_IN_USE_EXCEPTION", "Email уже используется");
    public static final Status NOT_COMPLETED_REQUEST_EXCEPTION = new Status(409, "NOT_COMPLETED_REQUEST_EXCEPTION", "У пользователя есть незавершённый запрос на изменение email");
    public static final Status CHANGE_EMAIL_CONFIRMATION_CODE_EXPIRED = new Status(408, "CHANGE_EMAIL_CONFIRMATION_CODE_EXPIRED", "Срок действия кода подтверждения истёк");
    public static final Status CHANGE_EMAIL_TOKEN_EXPIRED = new Status(410, "CHANGE_EMAIL_TOKEN_EXPIRED", "Срок действия токена истёк");
    public static final Status CHANGE_EMAIL_CONFIRMATION_CODE_INCORRECT = new Status(400, "CHANGE_EMAIL_CONFIRMATION_CODE_INCORRECT", "Неверный код подтверждения");
    public static final Status PASSWORD_NOT_VALID_EXCEPTION = new Status(400, "PASSWORD_NOT_VALID_EXCEPTION", "Невалидный пароль");
    public static final Status CHANGE_PASSWORD_REQUEST_ACTIVE_EXCEPTION = new Status(400, "CHANGE_PASSWORD_REQUEST_ACTIVE_EXCEPTION", "У пользователя есть активный запрос на изменение пароля");
    public static final Status EMPTY_PASSWORD_EXCEPTION = new Status(400, "EMPTY_PASSWORD_EXCEPTION", "Пароль не может быть пустым");
    public static final Status EMPTY_ENDS_PASSWORD_EXCEPTION = new Status(400, "EMPTY_ENDS_PASSWORD_EXCEPTION", "Пароль не может начинаться или заканчиваться пробелом");
    public static final Status PASSWORD_LENGTH_NOT_VALID_EXCEPTION = new Status(400, "PASSWORD_LENGTH_NOT_VALID_EXCEPTION", "Некорректная длина пароля. Должно быть от 8 до 128 символов");
    public static final Status PASSWORD_CONTAINS_NOT_VALID_SYMBOLS_EXCEPTION = new Status(400, "PASSWORD_CONTAINS_NOT_VALID_SYMBOLS_EXCEPTION", "Пароль содержит недопустимые символы");
    public static final Status CHANGE_PASSWORD_TOKEN_NOT_FOUND_EXCEPTION = new Status(400, "CHANGE_PASSWORD_TOKEN_NOT_FOUND_EXCEPTION", "Запрос не найден");
    public static final Status CHANGE_PASSWORD_TOKEN_EXPIRED_EXCEPTION = new Status(400, "CHANGE_PASSWORD_TOKEN_EXPIRED_EXCEPTION", "Срок действия токена истёк");
    public static final Status INVALID_PASSWORD_CHANGE_TOKEN = new Status(400, "INVALID_PASSWORD_CHANGE_TOKEN", "Недействительный токен изменения пароля");
    public static final Status PASSWORD_CHANGE_TOKEN_ALREADY_USED = new Status(409, "PASSWORD_CHANGE_TOKEN_ALREADY_USED", "Токен недействителен. Работа с запросом завершена");
    public static final Status REFRESH_TOKEN_INVALID_FORMAT = new Status(400, "REFRESH_TOKEN_INVALID_FORMAT", "Неверный формат токена");
    public static final Status NO_ACTIVE_SESSION = new Status(401, "NO_ACTIVE_SESSION", "Сессия отсутствует");
    public static final Status REFRESH_TOKEN_EXPIRED = new Status(401, "REFRESH_TOKEN_EXPIRED", "Срок действия токена истёк");
    public static final Status BAD_CREDENTIALS = new Status(401, "BAD_CREDENTIALS", "Проверьте введённые данные");
    public static final Status SESSION_NOT_FOUND = new Status(404, "SESSION_NOT_FOUND", "Сессия не найдена");
    public static final Status PHOTO_LIMIT_REACHED = new Status(400, "PHOTO_LIMIT_REACHED", "Загрузка запрещена! Максимальное количество фото");
    public static final Status PASSWORD_CHANGE_REQUEST_NOT_FOUND = new Status(404, "PASSWORD_CHANGE_REQUEST_NOT_FOUND", "Запрос на изменение пароля не найден");
    public static final Status PASSWORD_CHANGE_REQUEST_ALREADY_COMPLETED = new Status(409, "PASSWORD_CHANGE_REQUEST_ALREADY_COMPLETED", "Запрос на изменение пароля уже был обработан");
    public static final Status INCORRECT_CURRENT_PASSWORD = new Status(401, "INCORRECT_CURRENT_PASSWORD", "Текущий пароль указан неверно");
    public static final Status INCORRECT_TYPE_PASSWORD_CHANGE_TOKEN = new Status(400, "INCORRECT_TYPE_PASSWORD_CHANGE_TOKEN", "Неверный тип токена изменения пароля");
    public static final Status DESCRIPTION_EMPTY_EXCEPTION = new Status(400, "DESCRIPTION_EMPTY_EXCEPTION", "Описание не может быть пустым");
    public static final Status DESCRIPTION_LENGTH_EXCEPTION = new Status(400, "DESCRIPTION_LENGTH_EXCEPTION", "Некорректная длина описания");
    public static final Status DESCRIPTION_SYMBOL_EXCEPTION = new Status(400, "DESCRIPTION_SYMBOL_EXCEPTION", "Описание содержит недопустимые символы");
    public static final Status PHOTO_ALREADY_EXISTS = new Status(400, "PHOTO_ALREADY_EXISTS", "Фотография уже была загружена");
    public static final Status DATA_VALIDATION_ERROR = new Status(422, "DATA_VALIDATION_ERROR", "Ошибка валидации данных");

    // Ошибки размера файлов (413)
    public static final Status FILE_SIZE_EXCEEDED = new Status(413, "FILE_SIZE_EXCEEDED", "Размер файла превышает допустимый");
    public static final Status VIDEO_SIZE_EXCEEDED = new Status(413, "VIDEO_SIZE_EXCEEDED", "Размер видео превышает допустимый");
    public static final Status PHOTO_SIZE_EXCEEDED = new Status(413, "PHOTO_SIZE_EXCEEDED", "Размер фото превышает допустимый");

    // Ошибки аутентификации/авторизации (401, 403)
    public static final Status UNAUTHORIZED = new Status(401, "UNAUTHORIZED", "Требуется аутентификация");
    public static final Status FORBIDDEN = new Status(403, "FORBIDDEN", "Доступ запрещён");
    public static final Status ACTION_NOT_ALLOWED_EXCEPTION = new Status(403, "ACTION_NOT_ALLOWED_EXCEPTION", "Недостаточно прав для совершения действия");
    public static final Status PASSWORD_NOT_CORRECT_EXCEPTION = new Status(401, "PASSWORD_NOT_CORRECT_EXCEPTION", "Проверьте введённые данные");

    // Ресурсы не найдены (404)
    public static final Status NOT_FOUND = new Status(404, "NOT_FOUND", "Ресурс не найден");
    public static final Status USER_NOT_FOUND = new Status(404, "USER_NOT_FOUND", "Пользователь не найден");
    public static final Status USER_HAS_NO_PHOTO = new Status(404, "USER_HAS_NO_PHOTO", "У пользователя нет фотографии");
    public static final Status PHOTO_NOT_FOUND_EXCEPTION = new Status(404, "PHOTO_NOT_FOUND_EXCEPTION", "Фото не найдено");
    public static final Status VIDEO_NOT_FOUND = new Status(404, "VIDEO_NOT_FOUND", "Видео не найдено");
    public static final Status CHANGE_EMAIL_REQUEST_NOT_FOUND = new Status(404, "CHANGE_EMAIL_REQUEST_NOT_FOUND", "Ошибка! Запрос не найден");

    // Конфликты (409)
    public static final Status CONFLICT = new Status(409, "CONFLICT", "Конфликт данных");
    public static final Status VIDEO_ALREADY_EXISTS = new Status(409, "VIDEO_ALREADY_EXISTS", "Такое видео уже было загружено");
    public static final Status ONLY_ONE_PHOTO_EXCEPTION = new Status(409, "ONLY_ONE_PHOTO_EXCEPTION", "");
    public static final Status PHOTO_ALREADY_MAIN_EXCEPTION = new Status(409, "PHOTO_ALREADY_MAIN_EXCEPTION", "Фото уже является главным");
    public static final Status DUPLICATE_FILE = new Status(409, "DUPLICATE_FILE", "Файл уже существует");
    public static final Status CHANGE_PASSWORD_REQUEST_COMPLETE_EXCEPTION = new Status(410, "CHANGE_PASSWORD_REQUEST_COMPLETE_EXCEPTION", "Запрос на изменение пароля не найден или работа с ним завершена");

    // Ошибки обработки файлов
    public static final Status FILE_PROCESSING_ERROR = new Status(400, "FILE_PROCESSING_ERROR", "Ошибка обработки файла");
    public static final Status FILE_CORRUPTED = new Status(400, "FILE_CORRUPTED", "Файл повреждён");
    public static final Status FILE_READ_ERROR = new Status(400, "FILE_READ_ERROR", "Ошибка чтения файла");
    public static final Status NO_SUCH_ALGORITHM_EXCEPTION = new Status(400, "NO_SUCH_ALGORITHM_EXCEPTION", "Алгоритм не поддерживается");
    public static final Status INCORRECT_TYPE_EMAIL_CONFIRMATION_TOKEN = new Status(400, "INCORRECT_TYPE_EMAIL_CONFIRMATION_TOKEN", "Неверный тип токена");

    // ======================
    // ОШИБКИ СЕРВЕРА (5xx)
    // ======================
    public static final Status INTERNAL_SERVER_ERROR = new Status(500, "INTERNAL_SERVER_ERROR", "Внутренняя ошибка сервера");
    public static final Status IO_ERROR = new Status(500, "IO_ERROR", "Ошибка ввода-вывода");
    public static final Status DATABASE_ERROR = new Status(500, "DATABASE_ERROR", "Ошибка базы данных");
    public static final Status EXTERNAL_SERVICE_ERROR = new Status(500, "EXTERNAL_SERVICE_ERROR", "Ошибка внешнего сервиса");
    public static final Status STORAGE_ERROR = new Status(500, "STORAGE_ERROR", "Ошибка хранилища");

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

    // Метод для создания кастомного статуса
    public static Status custom(int code, String action, String message) {
        return new Status(code, action, message);
    }
}