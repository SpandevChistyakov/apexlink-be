package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class HouseConverter implements AttributeConverter<House, String> {

    @Override
    public String convertToDatabaseColumn(House attr) {

        return attr == null ? null : attr.getCode();
    }

    @Override
    public House convertToEntityAttribute(String dbData) {

        return dbData == null ? null : House.fromCode(dbData);
    }
}
