package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.Gender;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class GenderConverter implements AttributeConverter<Gender, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Gender attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public Gender convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return Gender.fromId(dbData);
    }
}
