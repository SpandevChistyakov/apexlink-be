package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SmokingConverter implements AttributeConverter<Smoking, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Smoking attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public Smoking convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return Smoking.fromId(dbData);
    }
}
