package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LanguagesConverter implements AttributeConverter<Languages, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Languages attr) {

        return attr == null ? null : attr.getId();
    }

    @Override
    public Languages convertToEntityAttribute(Integer dbData) {

        return Languages.fromId(dbData);
    }
}
