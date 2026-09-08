package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public enum VerificationPhotoBlockReason {

    VERIFICATION_NO_PHOTO(1, "Отсутствует подписанный лист", "На фото отсутствует подписанный лист с указанным текстом. Пожалуйста, сделайте новое фото с чёткой надписью"),
    VERIFICATION_TEXT_MISMATCH(2, "Текст не совпадает", "Текст на листе не совпадает с тем, что мы просили написать. Проверьте, правильно ли вы указали название платформы и дату"),
    VERIFICATION_UNREADABLE_TEXT(3, "Нечитаемый текст", "Текст на листе нечитаем (слишком мелкий, смазанный, плохой контраст). Сделайте фото с более чёткой надписью"),
    VERIFICATION_FACE_HIDDEN(4, "Лицо скрыто или плохо видно", "Ваше лицо скрыто или плохо различимо. Для верификации необходимо, чтобы лицо было хорошо видно"),
    VERIFICATION_POOR_LIGHTING(5, "Слишком тёмное или светлое фото", "Фото слишком тёмное или пересвеченное. Сделайте снимок при хорошем освещении"),
    VERIFICATION_PAPER_COVERS_FACE(6, "Лист закрывает лицо", "Подписанный лист перекрывает часть лица. Держите его рядом с лицом, не закрывая его"),
    VERIFICATION_PARTIAL_FACE(7, "Видна только часть лица", "На фото видна только часть лица (например, только глаза или профиль). Требуется фото анфас, с полным лицом"),
    VERIFICATION_NOT_REAL_PHOTO(8, "Фото не настоящее", "Фото является скриншотом, фотографией экрана или рисунком. Сделайте реальное фото себя с подписанным листом"),
    VERIFICATION_EXTRA_TEXT(9, "На листе посторонние надписи", "Лист содержит лишние надписи или рисунки, которые мешают верификации"),
    VERIFICATION_PAPER_TOO_SMALL(10, "Слишком маленький лист", "Лист слишком маленький — текст не помещается или плохо виден"),
    VERIFICATION_WRONG_DATE(11, "Фото сделано не в день верификации", "Указанная дата не совпадает с днём загрузки. Пожалуйста, сделайте фото с сегодняшней датой"),
    VERIFICATION_DATE_UNREADABLE(12, "Нечитаемая дата", "Дата на листе отсутствует или не читается. Убедитесь, что вы указали сегодняшнюю дату разборчивым почерком");

    private static final Map<Integer, VerificationPhotoBlockReason> BY_ID = new HashMap<>();

    public static final List<VerificationPhotoBlockReason.BlockReasonDto> CATEGORIES = new ArrayList<>();

    static {
        for (VerificationPhotoBlockReason reason : values()) {
            BY_ID.put(reason.id, reason);
            CATEGORIES.add(new VerificationPhotoBlockReason.BlockReasonDto(reason.id, reason.name, reason.getDescription()));
        }
    }

    private final Integer id;

    private final String name;

    private final String description;

    VerificationPhotoBlockReason(Integer id, String name, String description) {

        this.id = id;
        this.name = name;
        this.description = description;
    }

    @JsonCreator
    public static VerificationPhotoBlockReason fromId(Integer id) {

        if (id == null) return null;
        VerificationPhotoBlockReason result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный BlockTextReason ID: " + id);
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

    @Getter
    public static class BlockReasonDto {

        private final Integer id;

        private final String name;

        private final String description;

        public BlockReasonDto(Integer id, String name, String description) {

            this.id = id;
            this.name = name;
            this.description = description;
        }
    }
}