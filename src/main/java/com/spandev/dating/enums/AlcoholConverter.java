package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AlcoholConverter implements AttributeConverter<Alcohol, String> {

    @Override
    public String convertToDatabaseColumn(Alcohol attr) {

        return attr == null ? null : attr.getCode();
    }

    @Override
    public Alcohol convertToEntityAttribute(String dbData) {

        return dbData == null ? null : Alcohol.fromCode(dbData);
    }
}
