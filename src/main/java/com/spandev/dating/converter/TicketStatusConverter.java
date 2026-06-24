package com.spandev.dating.converter;

import com.spandev.dating.enums.ticket.TicketStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class TicketStatusConverter implements AttributeConverter<TicketStatus, Integer> {

    @Override
    public Integer convertToDatabaseColumn(TicketStatus attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public TicketStatus convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return TicketStatus.fromId(dbData);
    }
}
