package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class HairConverter implements AttributeConverter<Hair, String> {

    @Override
    public String convertToDatabaseColumn(Hair attr) {

        return attr == null ? null : attr.getCode();
    }

    @Override
    public Hair convertToEntityAttribute(String dbData) {

        return dbData == null ? null : Hair.fromCode(dbData);
    }
}
