package com.spandev.dating.converter;

import com.spandev.dating.enums.PhotoStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class PhotoStatusConverter implements AttributeConverter<PhotoStatus, Integer> {

    @Override
    public Integer convertToDatabaseColumn(PhotoStatus attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public PhotoStatus convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return PhotoStatus.fromId(dbData);
    }
}
