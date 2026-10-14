package com.spandev.dating.enums;

import lombok.Getter;

/**
 * Варианты кропов, которые генерируются на бэке.
 * Должны совпадать с тем, что фронт ожидает в URL'ах (см. PhotoSize).
 * <p>
 * Поля:
 * - fileName    — имя файла в S3 (например, "view2x.webp")
 * - outputW     — выходная ширина
 * - outputH     — выходная высота
 * - aspectRatio — соотношение сторон для кропа (outW/outH)
 * - faceBased   — использовать ли faceBox для позиционирования
 */
@Getter
public enum PhotoCropVariant {

    // Оригинал — не кроп, а просто пережатие в webp q=0.9
    ORIGIN("origin", 0, 0, 0, false),

    // Ресайз оригинала по большей стороне (без кропа)
    VIEW_2X("view2x", 2000, 0, 0, false),   // outH вычисляется от outW
    VIEW_3X("view3x", 3000, 0, 0, false),

    // Для страниц поиска/главной/гости/избранное
    GALLERY_DT_2X("galleryDt2x", 570, 672, 570f / 672f, true),

    // Кропы под конкретные контексты
    THUMB_DT_2X("thumbDt2x", 164, 164, 1.0f, true),
    THUMB_DT_3X("thumbDt3x", 246, 246, 1.0f, true),

    USER_PROFILE_DT_2X("userProfileDt2x", 790, 890, 790f / 890f, true),
    USER_PROFILE_DT_3X("userProfileDt3x", 1185, 1335, 1185f / 1335f, true),

    MY_PROFILE_DT_2X("myProfileDt2x", 558, 694, 558f / 694f, true),
    MY_PROFILE_DT_3X("myProfileDt3x", 837, 1041, 837f / 1041f, true),

    AVATAR_HD_2X("avatarHd2x", 64, 64, 1.0f, true),
    AVATAR_HD_3X("avatarHd3x", 96, 96, 1.0f, true);

    private final String fileName;

    private final int outputW;

    private final int outputH;

    private final float aspectRatio;

    private final boolean faceBased;

    PhotoCropVariant(String fileName, int outputW, int outputH, float aspectRatio, boolean faceBased) {

        this.fileName = fileName;
        this.outputW = outputW;
        this.outputH = outputH;
        this.aspectRatio = aspectRatio;
        this.faceBased = faceBased;
    }

    /**
     * Варианты, которые генерируются для каждого фото.
     * 6 основных: origin, view2x, thumbDt2x, userProfileDt2x, myProfileDt2x, avatarHd2x.
     */
    public static PhotoCropVariant[] defaultVariants() {

        return new PhotoCropVariant[]{
                ORIGIN,
                VIEW_2X,
                GALLERY_DT_2X,
                THUMB_DT_2X,
                USER_PROFILE_DT_2X,
                MY_PROFILE_DT_2X,
                AVATAR_HD_2X
        };
    }
}