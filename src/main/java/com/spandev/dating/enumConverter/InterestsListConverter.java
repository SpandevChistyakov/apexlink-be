package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.Interests;
import jakarta.persistence.Converter;

@Converter
public class InterestsListConverter extends EnumListConverter<Interests> {

    public InterestsListConverter() {

        super(Interests::fromId);
    }

    @Override
    protected Integer getIdFromEnum(Interests enumValue) {

        return enumValue.getId();
    }
}
