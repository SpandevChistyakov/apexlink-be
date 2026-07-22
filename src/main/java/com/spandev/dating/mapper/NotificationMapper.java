package com.spandev.dating.mapper;

import com.spandev.dating.configuration.CentralMapperConfig;
import com.spandev.dating.dto.NotificationDto;
import com.spandev.dating.entity.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = CentralMapperConfig.class)
public interface NotificationMapper {

    @Mapping(target = "operationType", ignore = true)
    @Mapping(target = "message", ignore = true)
    @Mapping(target = "checked", source = ".", qualifiedByName = "mapToChecked")
    NotificationDto toDto(Notification notification);

    @Named("mapToChecked")
    default boolean mapToChecked(Notification notification) {

        return notification.getReadAt() != null;
    }
}
