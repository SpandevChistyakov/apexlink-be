package com.spandev.dating.enums;

import lombok.Getter;

@Getter
public enum PhotoSize {

    // ========== ДЕСКТОП ==========
    // Галерея
    GALLERY_DT_2X("galleryDt2x."),
    GALLERY_DT_3X("galleryDt3x."),
    // Галерея blurred
    GALLERY_BLURRED_DT_2X("galleryBlurredDt2x."),
    GALLERY_BLURRED_DT_3X("galleryBlurredDt3x."),

    // Аватар в хедере
    AVATAR_HD_2X("avatarHd2x."),
    AVATAR_HD_3X("avatarHd3x."),

    // Мой профиль (крупный аватар)
    MY_PROFILE_DT_2X("myProfileDt2x."),
    MY_PROFILE_DT_3X("myProfileDt3x."),

    // Профиль другого пользователя
    USER_PROFILE_DT_2X("userProfileDt2x."),
    USER_PROFILE_DT_3X("userProfileDt3x."),

    // Миниатюры
    THUMB_DT_2X("thumbDt2x."),
    THUMB_DT_3X("thumbDt3x."),

    // ========== МОБИЛА ==========
    // Галерея
    GALLERY_MB_2X("galleryMb2x."),
    GALLERY_MB_3X("galleryMb3x."),
    // Галерея blurred
    GALLERY_BLURRED_MB_2X("galleryBlurredMb2x."),
    GALLERY_BLURRED_MB_3X("galleryBlurredMb3x."),

    // Чужой профиль
    PROFILE_MB_2X("profileMb2x."),
    PROFILE_MB_3X("profileMb3x."),

    // Мой профиль (аватар)
    MY_PROFILE_MB_2X("thumbDt2x."),
    MY_PROFILE_MB_3X("thumbDt3x."),

    // Просмотр фото
    VIEW_2X("view2x."),
    VIEW_3X("view3x."),

    // Оригинал
    ORIGIN("origin.");

    private final String name;

    PhotoSize(String name) {

        this.name = name;
    }

}
