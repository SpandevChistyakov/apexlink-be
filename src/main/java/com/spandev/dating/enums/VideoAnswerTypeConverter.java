package com.spandev.dating.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;

@Converter
@Slf4j
public class VideoAnswerTypeConverter implements AttributeConverter<VideoAnswerType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(VideoAnswerType attribute) {
        log.debug("Converting VideoAnswerType to DB: {}", attribute);
        if (attribute == null) {
            log.debug("Attribute is null, returning null");
            return null;
        }
        Integer result = attribute.getId();
        log.debug("Returning ID: {}", result);
        return result;
    }

    @Override
    public VideoAnswerType convertToEntityAttribute(Integer dbData) {
        log.debug("Converting from DB to VideoAnswerType: {}", dbData);
        if (dbData == null) {
            log.warn("DB data is null, returning null");
            return null;
        }
        try {
            VideoAnswerType result = VideoAnswerType.fromId(dbData);
            log.debug("Successfully converted {} to {}", dbData, result);
            return result;
        } catch (IllegalArgumentException e) {
            log.error("Failed to convert DB value {} to VideoAnswerType: {}", dbData, e.getMessage());
            return null;
        }
    }
}
