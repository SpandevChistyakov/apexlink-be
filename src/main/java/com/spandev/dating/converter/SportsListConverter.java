package com.spandev.dating.converter;

import com.spandev.dating.enums.Sports;
import jakarta.persistence.Converter;

@Converter
public class SportsListConverter extends EnumListConverter<Sports> {

    public SportsListConverter() {

        super(Sports::fromId);
    }

    @Override
    protected Integer getIdFromEnum(Sports enumValue) {

        return enumValue.getId();
    }
}
