package com.spandev.dating.converter;

import com.spandev.dating.enums.ConflictStyle;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ConflictStyleConverter implements AttributeConverter<ConflictStyle, Integer> {

    @Override
    public Integer convertToDatabaseColumn(ConflictStyle attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public ConflictStyle convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return ConflictStyle.fromId(dbData);
    }
}
