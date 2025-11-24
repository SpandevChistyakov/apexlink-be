package com.spandev.dating.converter;

import com.spandev.dating.enums.BodyFeatures;
import jakarta.persistence.Converter;

@Converter
public class BodyFeaturesListConverter extends EnumListConverter<BodyFeatures> {

    public BodyFeaturesListConverter() {

        super(BodyFeatures::fromId);
    }

    @Override
    protected Integer getIdFromEnum(BodyFeatures enumValue) {

        return enumValue.getId();
    }
}
