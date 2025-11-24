package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class WealthConverter implements AttributeConverter<Wealth, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Wealth attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public Wealth convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return Wealth.fromId(dbData);
    }
}
