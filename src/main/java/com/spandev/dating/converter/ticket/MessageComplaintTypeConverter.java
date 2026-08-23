package com.spandev.dating.converter.ticket;

import com.spandev.dating.enums.ticket.MessageComplaintType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class MessageComplaintTypeConverter implements AttributeConverter<MessageComplaintType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(MessageComplaintType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public MessageComplaintType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return MessageComplaintType.fromId(dbData);
    }
}
