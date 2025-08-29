package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class EducationConverter implements AttributeConverter<Education, String> {

    @Override
    public String convertToDatabaseColumn(Education attr) {

        return attr == null ? null : attr.getCode();
    }

    @Override
    public Education convertToEntityAttribute(String dbData) {

        return dbData == null ? null : Education.fromCode(dbData);
    }
}
