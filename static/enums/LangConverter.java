package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class LangConverter implements AttributeConverter<Lang, String> {

    @Override
    public String convertToDatabaseColumn(Lang attr) {

        return attr == null ? null : attr.getCode();
    }

    @Override
    public Lang convertToEntityAttribute(String dbData) {

        return dbData == null ? null : Lang.fromCode(dbData);
    }
}
