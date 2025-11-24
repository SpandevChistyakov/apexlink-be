package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AutoConverter implements AttributeConverter<Auto, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Auto attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public Auto convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return Auto.fromId(dbData);
    }
}
