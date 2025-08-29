package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SportConverter implements AttributeConverter<Sport, String> {

    @Override
    public String convertToDatabaseColumn(Sport attr) {

        return attr == null ? null : attr.getCode();
    }

    @Override
    public Sport convertToEntityAttribute(String dbData) {

        return dbData == null ? null : Sport.fromCode(dbData);
    }
}
