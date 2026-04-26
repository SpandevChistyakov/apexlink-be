package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.messages.InitiatorType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class InitiatorTypeConverter implements AttributeConverter<InitiatorType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(InitiatorType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public InitiatorType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return InitiatorType.fromId(dbData);
    }
}
