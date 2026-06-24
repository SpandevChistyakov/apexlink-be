package com.spandev.dating.converter.ticket;

import com.spandev.dating.enums.ticket.ReportedContentType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ReportedContentTypeConverter implements AttributeConverter<ReportedContentType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(ReportedContentType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public ReportedContentType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return ReportedContentType.fromId(dbData);
    }
}
