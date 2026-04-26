package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.messages.MessageType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class MessageTypeConverter implements AttributeConverter<MessageType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(MessageType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public MessageType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return MessageType.fromId(dbData);
    }
}
