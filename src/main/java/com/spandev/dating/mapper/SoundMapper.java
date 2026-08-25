package com.spandev.dating.mapper;

import com.spandev.dating.configuration.CentralMapperConfig;
import com.spandev.dating.dto.GlobalSoundSettingsDto;
import com.spandev.dating.entity.SoundNotificationSettings;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = CentralMapperConfig.class)
public interface SoundMapper {

    @Mapping(target = "notifyChatMessages", source = ".", qualifiedByName = "mapToNotifyChatMessages")
    @Mapping(target = "notifyGuests", source = ".", qualifiedByName = "mapToNotifyGuests")
    @Mapping(target = "notifyGifts", source = ".", qualifiedByName = "mapToNotifyGifts")
    @Mapping(target = "notifySupport", source = ".", qualifiedByName = "mapToNotifySupport")
    @Mapping(target = "notifySystem", source = ".", qualifiedByName = "mapToNotifySystem")
    GlobalSoundSettingsDto toDto(SoundNotificationSettings settings);

    @Named("mapToNotifyChatMessages")
    default boolean mapToNotifyChatMessages(SoundNotificationSettings settings) {

        return settings != null && settings.isNotifyChatMessages();
    }

    @Named("mapToNotifyGuests")
    default boolean mapToNotifyGuests(SoundNotificationSettings settings) {

        return settings != null && settings.isNotifyGuests();
    }

    @Named("mapToNotifyGifts")
    default boolean mapToNotifyGifts(SoundNotificationSettings settings) {

        return settings != null && settings.isNotifyGifts();
    }

    @Named("mapToNotifySupport")
    default boolean mapToNotifySupport(SoundNotificationSettings settings) {

        return settings != null && settings.isNotifySupport();
    }

    @Named("mapToNotifySystem")
    default boolean mapToNotifySystem(SoundNotificationSettings settings) {

        return settings != null && settings.isNotifySystem();
    }
}
