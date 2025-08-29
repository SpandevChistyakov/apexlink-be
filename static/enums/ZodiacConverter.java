package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ZodiacConverter implements AttributeConverter<Zodiac, String> {

    @Override
    public String convertToDatabaseColumn(Zodiac attr) {

        return attr == null ? null : attr.getCode();
    }

    @Override
    public Zodiac convertToEntityAttribute(String dbData) {

        return dbData == null ? null : Zodiac.fromCode(dbData);
    }
}
