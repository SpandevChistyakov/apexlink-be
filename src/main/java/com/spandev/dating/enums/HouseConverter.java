package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class HouseConverter implements AttributeConverter<House, Integer> {

    @Override
    public Integer convertToDatabaseColumn(House attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public House convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return House.fromId(dbData);
    }
}
