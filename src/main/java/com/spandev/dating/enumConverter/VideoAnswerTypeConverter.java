package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.VideoAnswerType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;

@Converter
@Slf4j
public class VideoAnswerTypeConverter implements AttributeConverter<VideoAnswerType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(VideoAnswerType attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public VideoAnswerType convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return VideoAnswerType.fromId(dbData);
    }
}
