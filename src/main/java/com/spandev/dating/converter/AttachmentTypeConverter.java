package com.spandev.dating.converter;

import com.spandev.dating.enums.AttachmentType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AttachmentTypeConverter implements AttributeConverter<AttachmentType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(AttachmentType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public AttachmentType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return AttachmentType.fromId(dbData);
    }
}
