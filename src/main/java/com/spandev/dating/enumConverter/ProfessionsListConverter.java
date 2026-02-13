package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.Professions;
import jakarta.persistence.Converter;

@Converter
public class ProfessionsListConverter extends EnumListConverter<Professions> {

    public ProfessionsListConverter() {

        super(Professions::fromId);
    }

    @Override
    protected Integer getIdFromEnum(Professions enumValue) {

        return enumValue.getId();
    }
}
