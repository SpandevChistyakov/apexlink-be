package com.spandev.dating.converter;

import com.spandev.dating.enums.SocialEnergy;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class SocialEnergyConverter implements AttributeConverter<SocialEnergy, Integer> {

    @Override
    public Integer convertToDatabaseColumn(SocialEnergy attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public SocialEnergy convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return SocialEnergy.fromId(dbData);
    }
}
