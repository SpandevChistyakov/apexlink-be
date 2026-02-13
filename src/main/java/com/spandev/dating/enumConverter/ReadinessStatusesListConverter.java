package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.ReadinessStatuses;
import jakarta.persistence.Converter;

@Converter
public class ReadinessStatusesListConverter extends EnumListConverter<ReadinessStatuses> {

    public ReadinessStatusesListConverter() {

        super(ReadinessStatuses::fromId);
    }

    @Override
    protected Integer getIdFromEnum(ReadinessStatuses enumValue) {

        return enumValue.getId();
    }
}
