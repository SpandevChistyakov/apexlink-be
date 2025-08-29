package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PetsConverter implements AttributeConverter<Pets, String> {

    @Override
    public String convertToDatabaseColumn(Pets attr) {

        return attr == null ? null : attr.getCode();
    }

    @Override
    public Pets convertToEntityAttribute(String dbData) {

        return dbData == null ? null : Pets.fromCode(dbData);
    }
}
