package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ZodiacSignConverter implements AttributeConverter<ZodiacSign, Integer> {

    @Override
    public Integer convertToDatabaseColumn(ZodiacSign attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public ZodiacSign convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return ZodiacSign.fromId(dbData);
    }
}
