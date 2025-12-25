package com.spandev.dating.validator.impl;

import com.spandev.dating.dto.user.PersonalDataDto;
import com.spandev.dating.exception.PhotoDescriptionLengthException;
import com.spandev.dating.exception.PhotoDescriptionSymbolsException;
import com.spandev.dating.validator.Gender;
import com.spandev.dating.validator.iface.PersonalDataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static com.spandev.dating.constant.Constants.MAX_AGE;
import static com.spandev.dating.constant.Constants.MIN_AGE;

@Slf4j
@Service
@RequiredArgsConstructor
public class PersonalDataValidatorImpl implements PersonalDataValidator {


    @Override
    public boolean validateName(String name) {

        if (name == null) {
            log.warn("Name не может быть null");
            return false;
        }

        if (name.length() < 2 || name.length() > 20) {
            log.warn("Длина имени должна быть от 2 до 20 символов: {}", name);
            return false;
        }

        boolean containsOnlyLetters = name.matches("^[a-zA-Zа-яА-ЯёЁ\\s\\-]+$");
        if (!containsOnlyLetters) {
            log.warn("Имя может содержать только буквы, пробелы и дефис: {}", name);
            return false;
        }

        if (name.contains("  ") || name.contains("--")) {
            log.warn("Имя не должно содержать более одного пробела или дефиса подряд: {}", name);
            return false;
        }

        if (name.startsWith(" ") || name.endsWith(" ")) {
            log.warn("Имя не должно начинаться или заканчиваться пробелом: {}", name);
            return false;
        }

        if (name.startsWith("-") || name.endsWith("-")) {
            log.warn("Имя не должно начинаться или заканчиваться дефисом: {}", name);
            return false;
        }

        if (name.contains("- ") || name.contains(" -")) {
            log.warn("Имя не должно содержать дефис и пробел, следующие друг за другом: {}", name);
            return false;
        }

        return true;
    }

    @Override
    public boolean validateGender(int gender) {

        if (gender > 2 || gender < 1) {
            log.warn("Gender не может быть null");
            return false;
        }

        boolean isValid = Gender.isValid(gender);
        if (!isValid) {
            log.warn("Невалидное значение gender: {}", gender);
        }
        return isValid;
    }

    @Override
    public boolean validateBirthDate(LocalDate birthDate) {

        try {
            LocalDate today = LocalDate.now();

            // Проверяем, что дата не в будущем
            if (birthDate.isAfter(today)) {
                log.warn("Дата рождения не может быть в будущем: {}", birthDate);
                return false;
            }

            LocalDate minAgeDate = today.minusYears(MIN_AGE);
            LocalDate maxAgeDate = today.minusYears(MAX_AGE);

            if (birthDate.isAfter(minAgeDate)) {
                log.warn("Возраст пользователя должен быть не менее {} лет. Дата рождения: {}", MIN_AGE, birthDate);
                return false;
            }

            if (birthDate.isBefore(maxAgeDate)) {
                log.warn("Возраст пользователя должен быть не более {} лет. Дата рождения: {}", MAX_AGE, birthDate);
                return false;
            }

        } catch (DateTimeParseException e) {
            log.warn("Невалидная дата рождения: {}", birthDate);
            return false;
        }

        return true;
    }

    @Override
    public boolean validatePersonalData(PersonalDataDto dto) {

        return validateName(dto.getName()) && validateGender(dto.getGender()) && validateBirthDate(dto.getBirthDate());
    }

    @Override
    public boolean validateProfileStatus(String status) {

        if (status == null || status.isBlank()) {
            log.warn("Статус не может быть пустым или null");
            return false;
        }

        // Безопасное ограничение длины (защита от DoS)
        if (status.length() < 2 || status.length() > 200) {
            log.warn("Некорректная длина статуса: {}. Должно быть от 2 до 200 символов", status.length());
            return false;
        }

        // Проверка на допустимые символы (с кириллицей)
        if (!status.matches("^[\\p{L}\\p{N}\\p{P}\\p{S}\\x20-\\x7E]+$")) {
            log.warn("Статус содержит недопустимые символы");
            return false;
        }

        return true;
    }

    @Override
    public void validatePhotoDescription(String description) {

        if (description == null || description.isBlank()) {
            return;
        }

        if (description.length() == 1 || description.length() > 50) {
            log.warn("Некорректная длина описания: {}. Должно быть от 2 до 50 символов", description.length());
            throw new PhotoDescriptionLengthException("Некорректная длина описания: " + description.length() + ". Должно быть от 2 до 50 символов");
        }

        if (!description.matches("^[\\p{L}\\p{N}\\p{P}\\p{S}\\x20-\\x7E]+$")) {
            log.warn("Описание содержит недопустимые символы");
            throw new PhotoDescriptionSymbolsException("Описание содержит недопустимые символы");
        }
    }
}
