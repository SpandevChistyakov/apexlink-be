package com.spandev.dating.enumConverter;

import com.spandev.dating.enums.Goal;
import jakarta.persistence.Converter;

@Converter
public class GoalsListConverter extends EnumListConverter<Goal> {

    public GoalsListConverter() {

        super(Goal::fromId);
    }

    @Override
    protected Integer getIdFromEnum(Goal enumValue) {

        return enumValue.getId();
    }
}
