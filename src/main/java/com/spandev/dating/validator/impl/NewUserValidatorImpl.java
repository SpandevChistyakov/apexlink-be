package com.spandev.dating.validator.impl;

import com.spandev.dating.dto.user.UserRegDto;
import com.spandev.dating.enums.Goal;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.validator.iface.CityValidator;
import com.spandev.dating.validator.iface.DataValidator;
import com.spandev.dating.validator.iface.NewUserValidator;
import com.spandev.dating.validator.iface.PersonalDataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NewUserValidatorImpl implements NewUserValidator {

    private final CityValidator cityValidator;

    private final DataValidator dataValidator;

    private final PersonalDataValidator personalDataValidator;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RecoveryStatusCache recoveryStatusCache;

    @Override
    public boolean validateNewUserData(UserRegDto userRegDto) {

        try {
            boolean genderCorrect = personalDataValidator.validateGender(userRegDto.getGender());
            boolean nameCorrect = personalDataValidator.validateName(userRegDto.getName());
            boolean birthDateCorrect = personalDataValidator.validateBirthDate(userRegDto.getBirthDate());
            boolean goalCorrect = validateGoal(userRegDto);
            boolean cityCorrect = validateCity(userRegDto);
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

    private boolean validateGoal(UserRegDto userRegDto) {

        if (
                userRegDto.getGoal() == (Goal.ROMANCE.getId()) ||
                        userRegDto.getGoal() == (Goal.MARRIAGE.getId()) ||
                        userRegDto.getGoal() == (Goal.FRIENDSHIP.getId()) ||
                        userRegDto.getGoal() == (Goal.OPEN.getId())
        ) {

            return true;
        }

        log.warn("Невалидный goal");
        return false;
    }

    private boolean validateCity(UserRegDto userRegDto) {

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            log.warn("Флаг восстановления активен. Валидирую город без использования кэша");
            return cityValidator.validateCity(userRegDto.getCityId());
        } else {

            try {

                return cityValidator.validateCity(userRegDto);
            } catch (Exception e) {

                log.warn("Redis недоступен. Устанавливаю флаг восстановления в TRUE. Валидирую город без использования кэша");
                recoveryRepository.setRecoveryStatus(true);
                return cityValidator.validateCity(userRegDto.getCityId());
            }
        }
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