package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.Languages;
import jakarta.persistence.Converter;

@Converter
public class LanguagesListConverter extends EnumListConverter<Languages> {

    public LanguagesListConverter() {

        super(Languages::fromId);
    }

    @Override
    protected Integer getIdFromEnum(Languages enumValue) {

        return enumValue.getId();
    }
}
