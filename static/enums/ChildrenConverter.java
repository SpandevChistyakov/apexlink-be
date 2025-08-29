package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ChildrenConverter implements AttributeConverter<Children, String> {

    @Override
    public String convertToDatabaseColumn(Children attr) {

        return attr == null ? null : attr.getCode();
    }

    @Override
    public Children convertToEntityAttribute(String dbData) {

        return dbData == null ? null : Children.fromCode(dbData);
    }
}
