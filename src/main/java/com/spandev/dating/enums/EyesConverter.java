package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EyesConverter implements AttributeConverter<Eyes, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Eyes attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public Eyes convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return Eyes.fromId(dbData);
    }
}
