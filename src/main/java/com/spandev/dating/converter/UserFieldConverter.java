package com.spandev.dating.converter;

import com.spandev.dating.enums.UserField;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class UserFieldConverter implements AttributeConverter<UserField, Integer> {

    @Override
    public Integer convertToDatabaseColumn(UserField attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public UserField convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return UserField.fromId(dbData);
    }
}
