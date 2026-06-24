package com.spandev.dating.converter.ticket;

import com.spandev.dating.enums.ticket.ProfileComplaintType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ProfileComplaintTypeConverter implements AttributeConverter<ProfileComplaintType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(ProfileComplaintType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public ProfileComplaintType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return ProfileComplaintType.fromId(dbData);
    }
}
