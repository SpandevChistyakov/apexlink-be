package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.Alcohol;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AlcoholConverter implements AttributeConverter<Alcohol, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Alcohol attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public Alcohol convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return Alcohol.fromId(dbData);
    }
}
