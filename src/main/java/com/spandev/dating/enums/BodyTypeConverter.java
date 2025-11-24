package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class BodyTypeConverter implements AttributeConverter<BodyType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(BodyType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public BodyType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return BodyType.fromId(dbData);
    }
}
