package com.spandev.dating.converter;

import com.spandev.dating.enums.moderation.RestrictionType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class RestrictionTypeConverter implements AttributeConverter<RestrictionType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(RestrictionType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public RestrictionType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return RestrictionType.fromId(dbData);
    }
}
