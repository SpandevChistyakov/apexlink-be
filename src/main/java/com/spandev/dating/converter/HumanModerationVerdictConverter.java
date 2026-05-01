package com.spandev.dating.converter;

import com.spandev.dating.enums.moderation.HumanModerationVerdict;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class HumanModerationVerdictConverter implements AttributeConverter<HumanModerationVerdict, Integer> {

    @Override
    public Integer convertToDatabaseColumn(HumanModerationVerdict attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public HumanModerationVerdict convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return HumanModerationVerdict.fromId(dbData);
    }
}
