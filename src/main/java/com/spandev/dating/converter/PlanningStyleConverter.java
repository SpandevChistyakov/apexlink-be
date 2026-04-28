package com.spandev.dating.converter;

import com.spandev.dating.enums.PlanningStyle;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class PlanningStyleConverter implements AttributeConverter<PlanningStyle, Integer> {

    @Override
    public Integer convertToDatabaseColumn(PlanningStyle attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public PlanningStyle convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return PlanningStyle.fromId(dbData);
    }
}
