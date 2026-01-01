package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum ReadinessStatuses {
    COFFEE(1, true, "casual", "Выпить кофе", "☕"),
    WALK(2, true, "casual", "Прогуляться", "🚶"),
    DINNER(3, true, "casual", "Поужинать", "🍽️"),
    RUN(4, true, "sport", "Совместная пробежка", "🏃"),
    BICYCLE(5, true, "sport", "Покататься на велосипедах", "🚴"),
    CHAT(6, false, "online", "Пообщаться в чате", "💬"),
    MUSEUM(7, true, "culture", "Сходить в музей/на выставку", "🎨"),
    CINEMA(8, true, "culture", "Сходить в кино/театр", "🎬"),
    PHONE(9, false, "online", "Поболтать по телефону", "📞"),
    BOARDGAMES(10, true, "fun", "Сыграть в настолки (в игровом центре)", "🎲"),
    CONCERT(11, true, "culture", "Сходить на концерт", "🎵"),
    FRIENDLY_MEETING(12, true, "casual", "Встретиться и пообщаться", "😊"),
    NA(9999, false, "none", "Не указано", "");

    private static final Map<Integer, ReadinessStatuses> BY_ID = new HashMap<>();

    static {
        for (ReadinessStatuses status : values()) {
            BY_ID.put(status.id, status);
        }
    }

    private final Integer id;

    private final Boolean offlineContext;

    private final String activityContext;

    private final String name;

    private final String emoji;

    ReadinessStatuses(Integer id, Boolean offlineContext, String activityContext, String name, String emoji) {

        this.id = id;
        this.offlineContext = offlineContext;
        this.activityContext = activityContext;
        this.name = name;
        this.emoji = emoji;
    }

    @JsonCreator
    public static ReadinessStatuses fromId(Integer id) {

        if (id == null) return null;
        ReadinessStatuses result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Status ID: " + id);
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

    public Boolean isOfflineContext() {

        return offlineContext;
    }

    public String getDisplayName() {

        return name + " " + emoji;
    }
}