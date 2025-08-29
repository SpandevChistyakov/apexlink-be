package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RelationsConverter implements AttributeConverter<Relations, String> {

    @Override
    public String convertToDatabaseColumn(Relations attr) {

        return attr == null ? null : attr.getCode();
    }

    @Override
    public Relations convertToEntityAttribute(String dbData) {

        return dbData == null ? null : Relations.fromCode(dbData);
    }
}
