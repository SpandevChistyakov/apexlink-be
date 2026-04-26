package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.Goal;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class GoalConverter implements AttributeConverter<Goal, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Goal attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public Goal convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return Goal.fromId(dbData);
    }
}
