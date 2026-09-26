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
    // УСПЕХ (2xx)
    // ======================
    public static final Status SUCCESS = new Status(200, "SUCCESS", "Операция выполнена успешно");
    public static final Status VIDEO_BLOCKED = new Status(200, "VIDEO_BLOCKED", "Видео заблокировано");
    public static final Status SELF_DELETED = new Status(200, "SELF_DELETED", "Пользователь удалён по собственной инициативе");
    public static final Status USER_ACTIVE = new Status(200, "USER_ACTIVE", "Пользователь активен, восстановление не требуется");
    public static final Status USER_ACTIVATED = new Status(200, "USER_ACTIVATED", "Пользователь восстановлен, бан деактивирован");
    public static final Status BAN_DEACTIVATED_USER_SELF_DELETED = new Status(200, "BAN_DEACTIVATED_USER_SELF_DELETED", "Бан аннулирован. Пользователь удалён по собственной инициативе");
    public static final Status VIDEO_UNBLOCKED = new Status(200, "VIDEO_UNBLOCKED", "Видео разблокировано");
    public static final Status CHANGE_PASSWORD_TOKEN_VALID = new Status(200, "CHANGE_PASSWORD_TOKEN_VALID", "Токен валиден");
    public static final Status VIDEO_UPLOADED = new Status(200, "VIDEO_UPLOADED", "Видео успешно загружено");
    public static final Status PHOTO_UPLOADED = new Status(200, "PHOTO_UPLOADED", "Фото успешно загружено");
    public static final Status EMAIL_CHANGED = new Status(200, "EMAIL_CHANGED", "Email успешно изменён");
    public static final Status TICKET_CLOSED = new Status(200, "TICKET_CLOSED", "Тикет закрыт");
    public static final Status EMAIL_CHANGE_CANCELED = new Status(200, "EMAIL_CHANGE_CANCELED", "Изменение Email отменено");
    public static final Status PASSWORD_CHANGED = new Status(200, "PASSWORD_CHANGED", "Пароль успешно изменён. Используйте новый пароль для входа");
    public static final Status PASSWORD_CHANGE_CANCELED = new Status(200, "PASSWORD_CHANGE_CANCELED", "Изменение пароля отменено");

    public static final Status CHANGE_EMAIL_REQUEST_CREATED = new Status(201, "CHANGE_EMAIL_REQUEST_CREATED", "Запрос на смену Email создан");
    public static final Status CHANGE_PASSWORD_REQUEST_CREATED = new Status(201, "CHANGE_PASSWORD_REQUEST_CREATED", "Запрос на смену пароля пользователя создан");
    public static final Status PASSWORD_CHANGE_REQUEST_CREATED = new Status(201, "PASSWORD_CHANGE_REQUEST_CREATED", "Запрос на смену пароля создан");

    // ======================
    // ОШИБКИ КЛИЕНТА (4xx)
    // ======================

    // --- 400 Bad Request ---
    public static final Status BAD_REQUEST = new Status(400, "BAD_REQUEST", "Некорректный запрос");
    public static final Status UNEXPECTED_TICKET_TYPE = new Status(400, "UNEXPECTED_TICKET_TYPE", "Невалидный тип тикета");
    public static final Status INVALID_CONFIRMATION_CODE = new Status(400, "INVALID_CONFIRMATION_CODE", "Невалидный код подтрерждения");
    public static final Status INCORRECT_CONFIRMATION_CODE = new Status(400, "INCORRECT_CONFIRMATION_CODE", "Неверный код подтрерждения");
    public static final Status RESERVATION_CONFIRMATION_CODE_EXPIRED = new Status(400, "RESERVATION_CONFIRMATION_CODE_EXPIRED", "Код подтверждения просрочен");
    public static final Status DATA_VALIDATION_EXCEPTION = new Status(400, "DATA_VALIDATION_EXCEPTION", "Ошибка валидации данных");
    public static final Status EMAIL_REGISTRY_NOT_FOUND = new Status(400, "EMAIL_REGISTRY_NOT_FOUND", "Запись о зарезервированном email не найдена");
    public static final Status USER_DELETED = new Status(400, "USER_DELETED", "Профиль недоступен");
    public static final Status ACCESS_DENIED = new Status(400, "ACCESS_DENIED", "Действие запрещено");
    public static final Status TEXT_LENGTH_EXCEPTION = new Status(400, "TEXT_LENGTH_EXCEPTION", "Некорректная длина текста");
    public static final Status TEXT_SYMBOL_EXCEPTION = new Status(400, "TEXT_SYMBOL_EXCEPTION", "Текст содержит недопустимые символы");
    public static final Status NOT_VERIFIED = new Status(400, "NOT_VERIFIED", "Пользователь не верифицирован");
    public static final Status UNKNOWN_EVENT_TYPE = new Status(400, "UNKNOWN_EVENT_TYPE", "Unknown event type");
    public static final Status UNKNOWN_OPERATION = new Status(400, "UNKNOWN_OPERATION", "Неизвестная операция");
    public static final Status INVALID_VIDEO = new Status(400, "INVALID_VIDEO", "Некорректное видео");
    public static final Status USER_ALREADY_IN_FAVORITE_LIST = new Status(400, "USER_ALREADY_IN_FAVORITE_LIST", "Пользователь уже находится в списке избранных");
    public static final Status FAVORITE_LIMIT_REACHED = new Status(400, "FAVORITE_LIMIT_REACHED", "Лимит достигнут");
    public static final Status USER_ACCOUNT_DELETED = new Status(400, "USER_ACCOUNT_DELETED", "Пользователь удалён");
    public static final Status SELF_PUNISH_EXCEPTION = new Status(400, "SELF_PUNISH_EXCEPTION", "Самого себя добавлять в ЧС запрещено");
    public static final Status VIDEO_DURATION_EXCEEDED = new Status(400, "VIDEO_DURATION_EXCEEDED", "Длительность видео превышает допустимую");
    public static final Status INVALID_VIDEO_FORMAT = new Status(400, "INVALID_VIDEO_FORMAT", "Некорректный формат видео");
    public static final Status INVALID_FILE_TYPE = new Status(400, "INVALID_FILE_TYPE", "Некорректный тип файла");
    public static final Status INVALID_FILE_SIZE = new Status(400, "INVALID_FILE_SIZE", "Некорректный размер файла");
    public static final Status INVALID_EMAIL_EXCEPTION = new Status(400, "INVALID_EMAIL_EXCEPTION", "Невалидный Email");
    public static final Status SELF_MESSAGE_EXCEPTION = new Status(400, "SELF_MESSAGE_EXCEPTION", "Отправка сообщения самому себе не поддерживается");
    public static final Status MSG_TOO_LONG_EXCEPTION = new Status(400, "MSG_TOO_LONG_EXCEPTION", "ОДлина сообщения превышает допустимый максимум");
    public static final Status CHANGE_EMAIL_CONFIRMATION_CODE_INCORRECT = new Status(400, "CHANGE_EMAIL_CONFIRMATION_CODE_INCORRECT", "Неверный код подтверждения");
    public static final Status PASSWORD_NOT_VALID_EXCEPTION = new Status(400, "PASSWORD_NOT_VALID_EXCEPTION", "Некорректный пароль");
    public static final Status CHANGE_PASSWORD_REQUEST_ACTIVE_EXCEPTION = new Status(400, "CHANGE_PASSWORD_REQUEST_ACTIVE_EXCEPTION", "У пользователя уже есть активный запрос на смену пароля");
    public static final Status EMPTY_PASSWORD_EXCEPTION = new Status(400, "EMPTY_PASSWORD_EXCEPTION", "Пароль не может быть пустым");
    public static final Status EMPTY_ENDS_PASSWORD_EXCEPTION = new Status(400, "EMPTY_ENDS_PASSWORD_EXCEPTION", "Пароль не может начинаться или заканчиваться пробелом");
    public static final Status PASSWORD_LENGTH_NOT_VALID_EXCEPTION = new Status(400, "PASSWORD_LENGTH_NOT_VALID_EXCEPTION", "Некорректная длина пароля. Длина должна быть от 8 до 128 символов");
    public static final Status PASSWORD_CONTAINS_NOT_VALID_SYMBOLS_EXCEPTION = new Status(400, "PASSWORD_CONTAINS_NOT_VALID_SYMBOLS_EXCEPTION", "Пароль содержит недопустимые символы");
    public static final Status CHANGE_PASSWORD_TOKEN_NOT_FOUND_EXCEPTION = new Status(400, "CHANGE_PASSWORD_TOKEN_NOT_FOUND_EXCEPTION", "Токен не найден");
    public static final Status CHANGE_PASSWORD_TOKEN_EXPIRED_EXCEPTION = new Status(400, "CHANGE_PASSWORD_TOKEN_EXPIRED_EXCEPTION", "Срок действия токена истёк");
    public static final Status INVALID_PASSWORD_CHANGE_TOKEN = new Status(400, "INVALID_PASSWORD_CHANGE_TOKEN", "Недействительный токен смены пароля");
    public static final Status REFRESH_TOKEN_INVALID_FORMAT = new Status(400, "REFRESH_TOKEN_INVALID_FORMAT", "Неверный формат refresh токена");
    public static final Status PHOTO_LIMIT_REACHED = new Status(400, "PHOTO_LIMIT_REACHED", "Лимит превышен! Разрешено максимум фото");
    public static final Status INCORRECT_TYPE_PASSWORD_CHANGE_TOKEN = new Status(400, "INCORRECT_TYPE_PASSWORD_CHANGE_TOKEN", "Неверный тип токена смены пароля");
    public static final Status DESCRIPTION_EMPTY_EXCEPTION = new Status(400, "DESCRIPTION_EMPTY_EXCEPTION", "Описание не может быть пустым");
    public static final Status DESCRIPTION_LENGTH_EXCEPTION = new Status(400, "DESCRIPTION_LENGTH_EXCEPTION", "Некорректная длина описания");
    public static final Status DESCRIPTION_SYMBOL_EXCEPTION = new Status(400, "DESCRIPTION_SYMBOL_EXCEPTION", "Описание содержит недопустимые символы");
    public static final Status PHOTO_ALREADY_EXISTS = new Status(400, "PHOTO_ALREADY_EXISTS", "У пользователя уже есть это фото");
    public static final Status FILE_PROCESSING_ERROR = new Status(400, "FILE_PROCESSING_ERROR", "Ошибка обработки файла");
    public static final Status FILE_CORRUPTED = new Status(400, "FILE_CORRUPTED", "Файл повреждён");
    public static final Status WRONG_TICKET_TYPE = new Status(400, "WRONG_TICKET_TYPE", "Неверный тип обращения");
    public static final Status FILE_READ_ERROR = new Status(400, "FILE_READ_ERROR", "Ошибка чтения файла");
    public static final Status NO_SUCH_ALGORITHM_EXCEPTION = new Status(400, "NO_SUCH_ALGORITHM_EXCEPTION", "Алгоритм не найден");
    public static final Status INCORRECT_TYPE_EMAIL_CONFIRMATION_TOKEN = new Status(400, "INCORRECT_TYPE_EMAIL_CONFIRMATION_TOKEN", "Неверный тип токена");
    public static final Status CONTENT_REJECTED = new Status(400, "CONTENT_REJECTED", "Контент отклонён модерацией");
    public static final Status ATTEMPTS_LIMIT_EXCEEDED = new Status(400, "ATTEMPTS_LIMIT_EXCEEDED", "Превышено количество попыток");

    // --- 401 Unauthorized ---
    public static final Status UNAUTHORIZED = new Status(401, "UNAUTHORIZED", "Требуется авторизация");
    public static final Status PASSWORD_CHANGE_TOKEN_EXPIRED = new Status(401, "PASSWORD_CHANGE_TOKEN_EXPIRED", "Срок действия токена истёк");
    public static final Status NO_ACTIVE_SESSION = new Status(401, "NO_ACTIVE_SESSION", "Нет активной сессии");
    public static final Status REFRESH_TOKEN_EXPIRED = new Status(401, "REFRESH_TOKEN_EXPIRED", "Срок действия токена обновления истёк");
    public static final Status BAD_CREDENTIALS = new Status(401, "BAD_CREDENTIALS", "Неверные учётные данные");
    public static final Status PASSWORD_NOT_CORRECT_EXCEPTION = new Status(401, "PASSWORD_NOT_CORRECT_EXCEPTION", "Неверный текущий пароль");
    public static final Status INCORRECT_CURRENT_PASSWORD = new Status(401, "INCORRECT_CURRENT_PASSWORD", "Введённый текущий пароль неверен");

    // --- 403 Forbidden ---
    public static final Status FORBIDDEN = new Status(403, "FORBIDDEN", "Доступ запрещён");
    public static final Status EDITING_WINDOW_CLOSED = new Status(403, "EDITING_WINDOW_CLOSED", "Редактирование сообщения запрещено");
    public static final Status OTHER_USER_MESSAGE_DELETE = new Status(403, "OTHER_USER_MESSAGE_DELETE", "Удалять можно только свои сообщения");
    public static final Status COMO_PUEDES_QUERERSE_TANTO = new Status(403, "COMO_PUEDES_QUERERSE_TANTO", "Cannot add yourself in favorite list");
    public static final Status SUPPORT_REQUEST_ACCESS_DENIED = new Status(403, "SUPPORT_REQUEST_ACCESS_DENIED", "Попытка создать обращение от имени другого пользователя");
    public static final Status MESSAGES_ACCESS_DENIED = new Status(403, "MESSAGES_ACCESS_DENIED", "Доступ к переписке запрещён");
    public static final Status ILLEGAL_ACCESS_TYPE = new Status(403, "ILLEGAL_ACCESS_TYPE", "Доступ запрещен");
    public static final Status ACTION_NOT_ALLOWED_EXCEPTION = new Status(403, "ACTION_NOT_ALLOWED_EXCEPTION", "Действие не разрешено");

    // --- 404 Not Found ---
    public static final Status ENTITY_NOT_FOUND = new Status(404, "ENTITY_NOT_FOUND", "Ресурс не найден");
    public static final Status MODERATION_NOT_FOUND = new Status(404, "MODERATION_NOT_FOUND", "Запись не найдена");
    public static final Status PHOTO_DESCRIPTION_NOT_FOUND = new Status(404, "PHOTO_DESCRIPTION_NOT_FOUND", "Описание не найдено. Возможно оно было удалено");
    public static final Status SESSION_NOT_FOUND = new Status(404, "SESSION_NOT_FOUND", "Сессия не найдена");
    public static final Status USER_NOT_FOUND = new Status(404, "USER_NOT_FOUND", "Пользователь не найден");
    public static final Status USER_HAS_NO_PHOTO = new Status(404, "USER_HAS_NO_PHOTO", "У пользователя нет фото");
    public static final Status PHOTO_NOT_FOUND_EXCEPTION = new Status(404, "PHOTO_NOT_FOUND_EXCEPTION", "Фото не найдено");
    public static final Status VIDEO_NOT_FOUND = new Status(404, "VIDEO_NOT_FOUND", "Видео не найдено");
    public static final Status RESERVED_USER_NOT_FOUND = new Status(404, "RESERVED_USER_NOT_FOUND", "Зарезервированный пользователь не найден");
    public static final Status VIDEO_NOT_FOUND_MUST_BE_DELETED = new Status(404, "VIDEO_NOT_FOUND_MUST_BE_DELETED", "Видео не найдено. Возможно оно удалено. Обновите данные");
    public static final Status CHANGE_EMAIL_REQUEST_NOT_FOUND = new Status(404, "CHANGE_EMAIL_REQUEST_NOT_FOUND", "Запрос на смену Email не найден");
    public static final Status PASSWORD_CHANGE_REQUEST_NOT_FOUND = new Status(404, "PASSWORD_CHANGE_REQUEST_NOT_FOUND", "Запрос на смену пароля не найден");

    // --- 408 Request Timeout ---
    public static final Status CHANGE_EMAIL_CONFIRMATION_CODE_EXPIRED = new Status(408, "CHANGE_EMAIL_CONFIRMATION_CODE_EXPIRED", "Срок действия кода подтверждения истёк");

    // --- 409 Conflict ---
    public static final Status CONFLICT = new Status(409, "CONFLICT", "Конфликт данных");
    public static final Status EMAIL_ALREADY_IN_USE_EXCEPTION = new Status(409, "EMAIL_ALREADY_IN_USE_EXCEPTION", "Email уже используется");
    public static final Status MESSAGE_REACTION_LIMIT_REACHED = new Status(409, "MESSAGE_REACTION_LIMIT_REACHED", "Достигнут лимит количества реакций на сообщение");
    public static final Status USER_ALREADY_BLOCKED = new Status(409, "USER_ALREADY_BLOCKED", "Пользователь уже заблокирован");
    public static final Status REACTION_ALREADY_EXISTS = new Status(409, "REACTION_ALREADY_EXISTS", "Такая реакция на сообщение уже существует");
    public static final Status DUPLICATE_SELF_DELETE_EXCEPTION = new Status(409, "DUPLICATE_SELF_DELETE_EXCEPTION", "Повторная попытка удалиться");
    public static final Status VIDEO_USER_MISMATCH = new Status(409, "VIDEO_USER_MISMATCH", "Видео не принадлежит указанному пользователю");
    public static final Status COMPLAINT_EXISTS = new Status(409, "COMPLAINT_EXISTS", "Жалоба на профиль уже зарегистрирована. Проверяется");
    public static final Status MSG_COMPLAINT_EXISTS = new Status(409, "MSG_COMPLAINT_EXISTS", "Жалоба на сообщение уже зарегистрирована. Проверяется");
    public static final Status PHOTO_DESCRIPTION_WAS_CHANGED = new Status(409, "PHOTO_DESCRIPTION_WAS_CHANGED", "Ошибка! Возможно описание было изменено пользователем");
    public static final Status TEXT_CHANGED = new Status(409, "TEXT_CHANGED", "Содержимое было изменено");
    public static final Status NOT_COMPLETED_REQUEST_EXCEPTION = new Status(409, "NOT_COMPLETED_REQUEST_EXCEPTION", "У пользователя уже есть незавершённый запрос на смену email");
    public static final Status PASSWORD_CHANGE_TOKEN_ALREADY_USED = new Status(409, "PASSWORD_CHANGE_TOKEN_ALREADY_USED", "Токен уже использован. Запросите новый");
    public static final Status PASSWORD_CHANGE_REQUEST_ALREADY_COMPLETED = new Status(409, "PASSWORD_CHANGE_REQUEST_ALREADY_COMPLETED", "Запрос на смену пароля уже был выполнен");
    public static final Status VIDEO_ALREADY_EXISTS = new Status(409, "VIDEO_ALREADY_EXISTS", "Видео уже есть у пользователя");
    public static final Status VIDEO_ALREADY_BLOCKED = new Status(409, "VIDEO_ALREADY_BLOCKED", "Видео уже заблокировано");
    public static final Status VIDEO_ALREADY_UNBLOCKED = new Status(409, "VIDEO_ALREADY_UNBLOCKED", "Видео уже активно");
    public static final Status VIDEO_IS_PENDING = new Status(409, "VIDEO_IS_PENDING", "Видео ожидает модерации");
    public static final Status ONLY_ONE_PHOTO_EXCEPTION = new Status(409, "ONLY_ONE_PHOTO_EXCEPTION", "Только одно фото");
    public static final Status PHOTO_ALREADY_MAIN_EXCEPTION = new Status(409, "PHOTO_ALREADY_MAIN_EXCEPTION", "Фото уже является главным");
    public static final Status MODERATION_NEEDED = new Status(409, "MODERATION_NEEDED", "Фото не может быть главным. Необходима модерация");
    public static final Status DUPLICATE_FILE = new Status(409, "DUPLICATE_FILE", "Файл уже существует");

    // --- 410 Gone ---
    public static final Status CHANGE_EMAIL_TOKEN_EXPIRED = new Status(410, "CHANGE_EMAIL_TOKEN_EXPIRED", "Срок действия токена истёк");
    public static final Status CHANGE_PASSWORD_REQUEST_COMPLETE_EXCEPTION = new Status(410, "CHANGE_PASSWORD_REQUEST_COMPLETE_EXCEPTION", "Запрос не найден, возможно, он уже выполнен или токен невалиден");

    // --- 413 Payload Too Large ---
    public static final Status FILE_SIZE_EXCEEDED = new Status(413, "FILE_SIZE_EXCEEDED", "Размер файла превышает допустимый");
    public static final Status VIDEO_SIZE_EXCEEDED = new Status(413, "VIDEO_SIZE_EXCEEDED", "Размер видео превышает допустимый");
    public static final Status PHOTO_SIZE_EXCEEDED = new Status(413, "PHOTO_SIZE_EXCEEDED", "Размер фото превышает допустимый");

    // --- 422 Unprocessable Entity ---
    public static final Status DATA_VALIDATION_ERROR = new Status(422, "DATA_VALIDATION_ERROR", "Ошибка валидации данных");

    // ======================
    // ОШИБКИ СЕРВЕРА (5xx)
    // ======================
    public static final Status INTERNAL_SERVER_ERROR = new Status(500, "INTERNAL_SERVER_ERROR", "Внутренняя ошибка сервера");
    public static final Status IO_ERROR = new Status(500, "IO_ERROR", "Ошибка ввода-вывода");
    public static final Status DATABASE_ERROR = new Status(500, "DATABASE_ERROR", "Ошибка базы данных");
    public static final Status EXTERNAL_SERVICE_ERROR = new Status(500, "EXTERNAL_SERVICE_ERROR", "Ошибка внешнего сервиса");
    public static final Status STORAGE_ERROR = new Status(500, "STORAGE_ERROR", "Ошибка хранилища");

    // ======================
    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
    // ======================
    public boolean isSuccess() {
        return code >= 200 && code < 300;
    }

    public boolean isClientError() {
        return code >= 400 && code < 500;
    }

    public boolean isServerError() {
        return code >= 500;
    }

    public static Status custom(int code, String action, String message) {
        return new Status(code, action, message);
    }
}