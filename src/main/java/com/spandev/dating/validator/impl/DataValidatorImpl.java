package com.spandev.dating.validator.impl;

import com.spandev.dating.validator.iface.DataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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

        // Проверка длины
        if (login.length() > 20 || login.length() < 2) {
            log.warn("Некорректная длина login: {}. Допустимо: 2-20 символов", login);
            return false;
        }

        // Более читаемое регулярное выражение
        if (!login.matches("^[a-z0-9_]+$")) {
            log.warn("Неверный формат login: {}. Допустимы: латинские буквы, цифры, подчеркивание", login);
            return false;
        }

        // Дополнительная проверка: не должен начинаться/заканчиваться с подчеркивания
        if (login.startsWith("_") || login.endsWith("_")) {
            log.warn("Login не может начинаться или заканчиваться подчеркиванием: {}", login);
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
}
