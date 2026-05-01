package com.spandev.dating.converter;

import com.spandev.dating.enums.moderation.AppealStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AppealStatusConverter implements AttributeConverter<AppealStatus, Integer> {

    @Override
    public Integer convertToDatabaseColumn(AppealStatus attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public AppealStatus convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return AppealStatus.fromId(dbData);
    }
}
