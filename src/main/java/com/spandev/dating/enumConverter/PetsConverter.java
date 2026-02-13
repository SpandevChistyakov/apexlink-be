package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.Pets;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class PetsConverter implements AttributeConverter<Pets, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Pets attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public Pets convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return Pets.fromId(dbData);
    }
}
