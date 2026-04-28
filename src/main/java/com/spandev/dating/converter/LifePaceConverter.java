package com.spandev.dating.converter;

import com.spandev.dating.enums.LifePace;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class LifePaceConverter implements AttributeConverter<LifePace, Integer> {

    @Override
    public Integer convertToDatabaseColumn(LifePace attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public LifePace convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return LifePace.fromId(dbData);
    }
}
