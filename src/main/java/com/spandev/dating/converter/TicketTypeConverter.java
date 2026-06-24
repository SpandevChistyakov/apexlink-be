package com.spandev.dating.converter;

import com.spandev.dating.enums.ticket.TicketType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class TicketTypeConverter implements AttributeConverter<TicketType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(TicketType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public TicketType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return TicketType.fromId(dbData);
    }
}
