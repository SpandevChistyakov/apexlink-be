package com.spandev.dating.converter;

import com.spandev.dating.enums.EmailHolderType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class EmailHolderTypeConverter implements AttributeConverter<EmailHolderType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(EmailHolderType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public EmailHolderType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return EmailHolderType.fromId(dbData);
    }
}
