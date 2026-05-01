package com.spandev.dating.converter;

import com.spandev.dating.enums.moderation.AiModerationVerdict;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AiModerationVerdictConverter implements AttributeConverter<AiModerationVerdict, Integer> {

    @Override
    public Integer convertToDatabaseColumn(AiModerationVerdict attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public AiModerationVerdict convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return AiModerationVerdict.fromId(dbData);
    }
}
