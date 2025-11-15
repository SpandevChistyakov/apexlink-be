package com.spandev.dating.validator.impl;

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
    public boolean validateLogin(String loginValue) {

        if (loginValue == null || loginValue.isBlank()) {
            log.warn("Login не может быть null или пустым");
            return false;
        }

        String login = loginValue.trim().toLowerCase();

        if (login.length() > 20 || login.length() < 2) {
            log.warn("Некорректная длина login: {}. Допустимо: 2-20 символов", login);
            return false;
        }

        if (!login.matches("^[a-z0-9_-]+$")) {
            log.warn("Неверный формат login: {}. Допустимы: латинские буквы, цифры, подчеркивание, дефис", login);
            return false;
        }

        // Дополнительная проверка: не должен начинаться/заканчиваться с подчеркивания или дефиса
        if (login.startsWith("_") || login.endsWith("_") || login.startsWith("-") || login.endsWith("-")) {
            log.warn("Login не может начинаться или заканчиваться подчеркиванием или дефисом: {}", login);
            return false;
        }

        // Дополнительная проверка: не должен включать 2 и более подряд подчеркивания или дефиса
        if (login.contains("__") || login.contains("--")) {
            log.warn("Login не может включать 2 и более подряд подчеркивания или дефиса: {}", login);
            return false;
        }

        // Дополнительная проверка: не должен включать подчеркивание и дефис, следующие друг за другом
        if (login.contains("-_") || login.contains("_-")) {
            log.warn("Login не может включать подчеркивание и дефис, следующие друг за другом: {}", login);
            return false;
        }

        // Дополнительная проверка: не только цифры
        if (login.matches("^[0-9]+$")) {
            log.warn("Login не может состоять только из цифр: {}", login);
            return false;
        }

        return true;
    }

    @Override
    public boolean validatePass(String pass) {

        if (pass == null || pass.isBlank()) {
            log.warn("Пароль не может быть пустым или null");
            return false;
        }

        // Безопасное ограничение длины (защита от DoS)
        if (pass.length() < 8 || pass.length() > 128) {
            log.warn("Некорректная длина пароля: {}. Должно быть от 8 до 128 символов", pass.length());
            return false;
        }

        // Проверка на допустимые символы
        if (!pass.matches("^[\\x20-\\x7E]+$")) {
            log.warn("Пароль содержит недопустимые символы");
            return false;
        }

        return true;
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

//        if (difference > RESERVE_NEW_USER_TOKEN_EXPIRATION_SECONDS) {
            if (difference > 3000000) {
            log.warn("TimeMark просрочен. Срок действия - 5 минут");
            return false;
        }

        return true;
    }
}
