package com.spandev.dating.enums.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public enum MuteInterval {

    TEN_MINUTES(1, 10 * 60, "10 минут"),
    THIRTY_MINUTES(2, 30 * 60, "30 минут"),
    ONE_HOUR(3, 60 * 60, "1 час"),
    TWO_HOURS(4, 2 * 60 * 60, "2 часа"),
    FOUR_HOURS(5, 4 * 60 * 60, "4 часа"),
    EIGHT_HOURS(6, 8 * 60 * 60, "8 часов"),
    TWENTY_FOUR_HOURS(7, 24 * 60 * 60, "24 часа"),
    THREE_DAYS(8, 3 * 24 * 60 * 60, "3 дня"),
    SEVEN_DAYS(9, 7 * 24 * 60 * 60, "7 дней");

    private static final Map<Integer, MuteInterval> BY_ID = new HashMap<>();

    public static final List<MuteInterval.MuteIntervalDto> INTERVALS = new ArrayList<>();

    static {
        for (MuteInterval interval : values()) {
            BY_ID.put(interval.id, interval);
            INTERVALS.add(new MuteInterval.MuteIntervalDto(interval.id, interval.seconds, interval.name));
        }
    }

    private final Integer id;

    private final Integer seconds;

    private final String name;

    MuteInterval(Integer id, Integer seconds, String name) {

        this.id = id;
        this.seconds = seconds;
        this.name = name;
    }

    @JsonCreator
    public static MuteInterval fromId(Integer id) {

        if (id == null) return null;
        MuteInterval result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный MessageType ID: " + id);
        }
        return result;
    }

    @JsonValue
    public Integer getId() {

        return id;
    }

    @Override
    public String toString() {

        return name;
    }

    // DTO для ответа
    @Getter
    public static class MuteIntervalDto {

        private final Integer id;

        private final Integer seconds;

        private final String name;

        public MuteIntervalDto(Integer id, Integer seconds, String name) {

            this.id = id;
            this.seconds = seconds;
            this.name = name;
        }
    }
}
