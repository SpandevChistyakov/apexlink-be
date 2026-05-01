package com.spandev.dating.converter;

import com.spandev.dating.enums.moderation.FinalModerationStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class FinalModerationStatusConverter implements AttributeConverter<FinalModerationStatus, Integer> {

    @Override
    public Integer convertToDatabaseColumn(FinalModerationStatus attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public FinalModerationStatus convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return FinalModerationStatus.fromId(dbData);
    }
}
