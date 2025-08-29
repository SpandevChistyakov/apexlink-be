package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class GoalConverter implements AttributeConverter<Goal, String> {

    @Override
    public String convertToDatabaseColumn(Goal attr) {

        return attr == null ? null : attr.getCode();
    }

    @Override
    public Goal convertToEntityAttribute(String dbData) {

        return dbData == null ? null : Goal.fromCode(dbData);
    }
}
