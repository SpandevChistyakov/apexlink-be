package com.spandev.dating.converter;

import com.spandev.dating.enums.TravelStyle;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class TravelStyleConverter implements AttributeConverter<TravelStyle, Integer> {

    @Override
    public Integer convertToDatabaseColumn(TravelStyle attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public TravelStyle convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return TravelStyle.fromId(dbData);
    }
}
