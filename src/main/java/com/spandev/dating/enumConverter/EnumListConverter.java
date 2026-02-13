package com.spandev.dating.enumConverter;

import jakarta.persistence.AttributeConverter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public abstract class EnumListConverter<T> implements AttributeConverter<List<T>, String> {

    private static final String DELIMITER = ",";

    private final Function<Integer, T> fromIdFunction;

    protected EnumListConverter(Function<Integer, T> fromIdFunction) {
        this.fromIdFunction = fromIdFunction;
    }

    @Override
    public String convertToDatabaseColumn(List<T> attributes) {
        if (attributes == null || attributes.isEmpty()) {
            return "";
        }

        String res = attributes.stream()
                .map(this::getIdFromEnum)
                .filter(id -> id != null && id > 0)
                .distinct()
                .sorted()
                .map(String::valueOf)
                .collect(Collectors.joining(DELIMITER));

        return res;
    }

    @Override
    public List<T> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return Collections.emptyList();
        }

        return Arrays.stream(dbData.split(DELIMITER))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Integer::valueOf)
                .filter(id -> id > 0) // Игнорируем отрицательные ID
                .map(fromIdFunction::apply)
                .filter(enumValue -> enumValue != null) // Фильтруем null значения
                .collect(Collectors.toList());
    }

    protected abstract Integer getIdFromEnum(T enumValue);
}