package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.DeletionReason;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class DeletionReasonConverter implements AttributeConverter<DeletionReason, Integer> {

    @Override
    public Integer convertToDatabaseColumn(DeletionReason attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public DeletionReason convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return DeletionReason.fromId(dbData);
    }
}
