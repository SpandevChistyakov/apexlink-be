package com.spandev.dating.validator.impl;

import com.spandev.dating.dto.user.UserRegDto;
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

        boolean containsOnlyLetters = userRegDto.getName().matches("^[a-zA-Zа-яА-ЯёЁ]+$");
        if (!containsOnlyLetters) {
            log.warn("Имя должно содержать только буквы: {}", userRegDto.getName());
        }
        return containsOnlyLetters;
    }

    private boolean validateBirthDate(UserRegDto userRegDto) {

        if (userRegDto.getBirthDate() == null) {
            log.warn("BirthDate не может быть null");
            return false;
        }

        String birthDateStr = userRegDto.getBirthDate();

        if (!birthDateStr.matches("^\\d{2}\\.\\d{2}\\.\\d{4}$")) {
            log.warn("Неверный формат даты рождения: {}. Ожидается: dd.MM.yyyy", birthDateStr);
            return false;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        try {
            LocalDate birthDate = LocalDate.parse(birthDateStr, formatter);
            LocalDate today = LocalDate.now();
            LocalDate minAgeDate = today.minusYears(MIN_AGE);
            LocalDate maxAgeDate = today.minusYears(MAX_AGE);

            if (birthDate.isAfter(minAgeDate)) {
                log.warn("Возраст пользователя должен быть не менее 18 лет. Дата рождения: {}", userRegDto.getBirthDate());
                return false;
            }

            if (birthDate.isBefore(maxAgeDate)) {
                log.warn("Возраст пользователя должен быть не более 99 лет. Дата рождения: {}", userRegDto.getBirthDate());
                return false;
            }
        } catch (DateTimeParseException e) {
            log.warn("Невалидная дата рождения: {}", userRegDto.getBirthDate());
            return false;
        }

        return true;
    }

    private boolean validateGoal(UserRegDto userRegDto) {

        if (userRegDto.getGoal() >= 1 && userRegDto.getGoal() <= 4) {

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

        return nowTime >= userRegDto.getTimeMark();
    }
}