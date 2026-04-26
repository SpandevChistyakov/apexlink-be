package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.AccessType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AccessTypeConverter implements AttributeConverter<AccessType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(AccessType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public AccessType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return AccessType.fromId(dbData);
    }
}
