package com.spandev.dating.converter;

import com.spandev.dating.enums.HumorStyle;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class HumorStyleConverter implements AttributeConverter<HumorStyle, Integer> {

    @Override
    public Integer convertToDatabaseColumn(HumorStyle attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public HumorStyle convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return HumorStyle.fromId(dbData);
    }
}
