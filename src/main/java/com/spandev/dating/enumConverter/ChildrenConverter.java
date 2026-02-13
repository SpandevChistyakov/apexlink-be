package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.Children;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ChildrenConverter implements AttributeConverter<Children, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Children attribute) {

        if (attribute == null) {
            return null;
        }
        return attribute.getId();
    }

    @Override
    public Children convertToEntityAttribute(Integer dbData) {

        if (dbData == null) {
            return null;
        }
        return Children.fromId(dbData);
    }
}
