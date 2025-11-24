package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class HairConverter implements AttributeConverter<Hair, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Hair attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public Hair convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return Hair.fromId(dbData);
    }
}
