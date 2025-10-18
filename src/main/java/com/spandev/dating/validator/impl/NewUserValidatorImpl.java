package com.spandev.dating.validator.impl;

import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.enums.Goal;
import com.spandev.dating.validator.Gender;
import com.spandev.dating.validator.iface.CityValidator;
import com.spandev.dating.validator.iface.DataValidator;
import com.spandev.dating.validator.iface.NewUserValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import static com.spandev.dating.constant.Constants.MAX_AGE;
import static com.spandev.dating.constant.Constants.MIN_AGE;

@Slf4j
@Service
@RequiredArgsConstructor
public class NewUserValidatorImpl implements NewUserValidator {

    private final CityValidator cityValidator;

    private final DataValidator dataValidator;

    @Override
    public boolean validateNewUserData(UserRegDto userRegDto) {

        try {
            boolean genderCorrect = validateGender(userRegDto);
            boolean nameCorrect = validateName(userRegDto);
            boolean birthDateCorrect = validateBirthDate(userRegDto);
            boolean goalCorrect = validateGoal(userRegDto);
            boolean cityCorrect = cityValidator.validateCity(userRegDto);
            boolean emailCorrect = dataValidator.validateEmail(userRegDto.getEmail());
            boolean timeMarkCorrect = validateTimeMark(userRegDto);

            return
                    genderCorrect &&
                            nameCorrect &&
                            birthDateCorrect &&
                            goalCorrect &&
                            cityCorrect &&
                            emailCorrect &&
                            timeMarkCorrect;
        } catch (Exception e) {
            log.error("Ошибка при валидации пользователя: {}", userRegDto, e);
            return false;
        }
    }

    private boolean validateGender(UserRegDto userRegDto) {

        if (userRegDto.getGender() == null) {
            log.warn("Gender не может быть null");
            return false;
        }

        boolean isValid = Gender.isValid(userRegDto.getGender());
        if (!isValid) {
            log.warn("Невалидное значение gender: {}", userRegDto.getGender());
        }
        return isValid;
    }

    private boolean validateName(UserRegDto userRegDto) {

        if (userRegDto.getName() == null) {
            log.warn("Name не может быть null");
            return false;
        }

        if (userRegDto.getName().length() < 2 || userRegDto.getName().length() > 20) {
            log.warn("Длина имени должна быть от 2 до 20 символов: {}", userRegDto.getName());
            return false;
        }

        boolean containsOnlyLetters = userRegDto.getName().matches("^[a-zA-Zа-яА-ЯёЁ\\s\\-]+$");
        if (!containsOnlyLetters) {
            log.warn("Имя может содержать только буквы, пробелы и дефис: {}", userRegDto.getName());
            return false;
        }

        if (userRegDto.getName().contains("  ") || userRegDto.getName().contains("--")) {
            log.warn("Имя не должно содержать более одного пробела или дефиса подряд: {}", userRegDto.getName());
            return false;
        }

        if (userRegDto.getName().startsWith(" ") || userRegDto.getName().endsWith(" ")) {
            log.warn("Имя не должно начинаться или заканчиваться пробелом: {}", userRegDto.getName());
            return false;
        }

        if (userRegDto.getName().startsWith("-") || userRegDto.getName().endsWith("-")) {
            log.warn("Имя не должно начинаться или заканчиваться дефисом: {}", userRegDto.getName());
            return false;
        }

        if (userRegDto.getName().contains("- ") || userRegDto.getName().contains(" -")) {
            log.warn("Имя не должно содержать дефис и пробел, следующие друг за другом: {}", userRegDto.getName());
            return false;
        }

        return true;
    }

    private boolean validateBirthDate(UserRegDto userRegDto) {

        if (userRegDto.getBirthDate() == null) {
            log.warn("BirthDate не может быть null");
            return false;
        }

        String birthDateStr = userRegDto.getBirthDate().toString().trim();

        if (!birthDateStr.matches("^\\d{2}\\.\\d{2}\\.\\d{4}$")) {
            log.warn("Неверный формат даты рождения: {}. Ожидается: dd.MM.yyyy", birthDateStr);
            return false;
        }

        // Дополнительная проверка на валидность даты
        if (!isStrictValidDate(birthDateStr)) {
            log.warn("Невалидная дата рождения: {}", birthDateStr);
            return false;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        try {
            LocalDate birthDate = LocalDate.parse(birthDateStr, formatter);
            LocalDate today = LocalDate.now();

            // Проверяем, что дата не в будущем
            if (birthDate.isAfter(today)) {
                log.warn("Дата рождения не может быть в будущем: {}", birthDateStr);
                return false;
            }

            LocalDate minAgeDate = today.minusYears(MIN_AGE);
            LocalDate maxAgeDate = today.minusYears(MAX_AGE);

            if (birthDate.isAfter(minAgeDate)) {
                log.warn("Возраст пользователя должен быть не менее {} лет. Дата рождения: {}", MIN_AGE, birthDateStr);
                return false;
            }

            if (birthDate.isBefore(maxAgeDate)) {
                log.warn("Возраст пользователя должен быть не более {} лет. Дата рождения: {}", MAX_AGE, birthDateStr);
                return false;
            }

        } catch (DateTimeParseException e) {
            log.warn("Невалидная дата рождения: {}", birthDateStr);
            return false;
        }

        return true;
    }

    private boolean isStrictValidDate(String dateStr) {

        try {
            String[] parts = dateStr.split("\\.");
            int day = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int year = Integer.parseInt(parts[2]);

            // Базовая проверка диапазонов
            if (month < 1 || month > 12) return false;
            if (day < 1 || day > 31) return false;

            // Проверка конкретных месяцев
            if ((month == 4 || month == 6 || month == 9 || month == 11) && day > 30) {
                return false;
            }

            // Проверка февраля
            if (month == 2) {
                boolean isLeapYear = (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0));
                if (isLeapYear && day > 29) return false;
                if (!isLeapYear && day > 28) return false;
            }

            // Дополнительная проверка через LocalDate
            LocalDate parsedDate = LocalDate.of(year, month, day);
            String formatted = parsedDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            return formatted.equals(dateStr); // Должно полностью совпадать

        } catch (Exception e) {
            return false;
        }
    }

    private boolean validateGoal(UserRegDto userRegDto) {

        if (
                userRegDto.getGoal().equals(Goal.ROMANCE.toString()) ||
                        userRegDto.getGoal().equals(Goal.MARRIAGE.toString()) ||
                        userRegDto.getGoal().equals(Goal.FRIENDSHIP.toString()) ||
                        userRegDto.getGoal().equals(Goal.OPEN.toString())
        ) {

            return true;
        }

        log.warn("Невалидный goal");
        return false;
    }

    private boolean validateTimeMark(UserRegDto userRegDto) {

        if (userRegDto.getTimeMark() <= 0) {
            log.warn("TimeMark должен быть положительным числом");
            return false;
        }

        long nowTime = System.currentTimeMillis() / 1000;

        long maxAllowedDelay = 5 * 60; // 5 минут
        if (nowTime - userRegDto.getTimeMark() > maxAllowedDelay) {
            log.warn("TimeMark слишком старый");
            return false;
        }

//        return nowTime >= userRegDto.getTimeMark();
        return true;
    }
}