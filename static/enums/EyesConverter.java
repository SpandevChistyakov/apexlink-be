package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EyesConverter implements AttributeConverter<Eyes, String> {

    @Override
    public String convertToDatabaseColumn(Eyes attr) {

        return attr == null ? null : attr.getCode();
    }

    @Override
    public Eyes convertToEntityAttribute(String dbData) {

        return dbData == null ? null : Eyes.fromCode(dbData);
    }
}
