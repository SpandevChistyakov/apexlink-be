package com.spandev.dating.validator.iface;

import com.spandev.dating.dto.user.PersonalDataDto;

import java.time.LocalDate;

public interface PersonalDataValidator {

    boolean validateName(String name);

    boolean validateGender(int gender);

    boolean validateBirthDate(LocalDate birthDate);

    boolean validatePersonalData(PersonalDataDto dto);

    boolean validateProfileStatus(String status);

    boolean validatePhotoDescription(String description);

}
