package com.spandev.dating.validator.impl;

import com.spandev.dating.exception.security.EmptyEndsPasswordException;
import com.spandev.dating.exception.security.EmptyPasswordException;
import com.spandev.dating.exception.security.PasswordContainsNotValidSymbolsException;
import com.spandev.dating.exception.security.PasswordNotValidException;
import com.spandev.dating.validator.iface.DataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static com.spandev.dating.constant.Constants.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataValidatorImpl implements DataValidator {

    @Override
    public boolean validateEmail(String email) {

        if (email == null || email.isBlank()) {
            log.warn("Email не может быть null или пустым");
            return false;
        }

        String mail = email.trim().toLowerCase();

        // Быстрая проверка длины
        if (mail.length() > 100 || mail.length() < 6) {
            log.warn("Некорректная длина email: {}", mail);
            return false;
        }

        // Основная проверка паттерна
        if (!mail.matches("^[a-z0-9._-]+@[a-z0-9.-]+\\.[a-z]{2,}$")) {
            log.warn("Неверный формат email: {}", mail);
            return false;
        }

        // Критически важные проверки структуры
        int atIndex = mail.indexOf('@');
        int dotIndex = mail.lastIndexOf('.');

        if (atIndex <= 0 || dotIndex <= atIndex + 1 || dotIndex == mail.length() - 1) {
            log.warn("Некорректная структура email: {}", mail);
            return false;
        }

        return true;
    }

    @Override
    public void validatePass(String pass) {

        if (pass == null || pass.isBlank()) {
            log.warn("Пароль не может быть пустым или null");
            throw new EmptyPasswordException("Пароль не может быть пустым");
        }

        if (pass.startsWith(" ") || pass.endsWith(" ")) {
            log.warn("Пароль не начинаться или заканчиваться пробелом");
            throw new EmptyEndsPasswordException("Пароль не начинаться или заканчиваться пробелом");
        }

        // Безопасное ограничение длины (защита от DoS)
        if (pass.length() < 8 || pass.length() > 128) {
            log.warn("Некорректная длина пароля: {}. Должно быть от 8 до 128 символов", pass.length());
            throw new PasswordNotValidException(String.format("Некорректная длина пароля: %s. Должно быть от 8 до 128 символов", pass.length()));
        }

        // Проверка на допустимые символы
        if (!pass.matches("^[\\x20-\\x7E]+$")) {
            log.warn("Пароль содержит недопустимые символы");
            throw new PasswordContainsNotValidSymbolsException("Пароль содержит недопустимые символы");
        }
    }

    @Override
    public boolean validateReserveNewUserToken(int token) {

        if (token < RESERVE_NEW_USER_MIN_TOKEN_VALUE || token > RESERVE_NEW_USER_MAX_TOKEN_VALUE) {
            log.warn("Токен должен быть числом в диапазоне от {} до {}", RESERVE_NEW_USER_MIN_TOKEN_VALUE, RESERVE_NEW_USER_MAX_TOKEN_VALUE);
            return false;
        }

        return true;
    }

    @Override
    public boolean validateReserveNewUserTimeMark(long timeMark) {

        long currentTime = System.currentTimeMillis() / 1000;
        long difference = currentTime - timeMark;

        if (difference < 0) {
            log.warn("TimeMark из будущего");
            return false;
        }

        if (difference > RESERVE_NEW_USER_TOKEN_EXPIRATION_SECONDS) {
            log.warn("TimeMark просрочен. Срок действия - 5 минут");
            return false;
        }

        return true;
    }
}
