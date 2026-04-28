package com.spandev.dating.converter;

import com.spandev.dating.enums.CommunicationFormat;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class CommunicationFormatConverter implements AttributeConverter<CommunicationFormat, Integer> {

    @Override
    public Integer convertToDatabaseColumn(CommunicationFormat attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public CommunicationFormat convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return CommunicationFormat.fromId(dbData);
    }
}
