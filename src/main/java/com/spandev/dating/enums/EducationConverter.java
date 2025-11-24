package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EducationConverter implements AttributeConverter<Education, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Education attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public Education convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return Education.fromId(dbData);
    }
}
