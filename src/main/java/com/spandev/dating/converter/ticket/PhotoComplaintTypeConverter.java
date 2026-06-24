package com.spandev.dating.converter.ticket;

import com.spandev.dating.enums.ticket.PhotoComplaintType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class PhotoComplaintTypeConverter implements AttributeConverter<PhotoComplaintType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(PhotoComplaintType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public PhotoComplaintType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return PhotoComplaintType.fromId(dbData);
    }
}
