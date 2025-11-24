package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RelationsConverter implements AttributeConverter<Relations, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Relations attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public Relations convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return Relations.fromId(dbData);
    }
}
