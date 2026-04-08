package com.spandev.dating.service.kafka.mapper;

import com.spandev.dating.configuration.CentralMapperConfig;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = CentralMapperConfig.class)
public interface ViewProfileUserMapper {

    @Mapping(target = "id", source = "viewerId")
    @Mapping(target = "uuidId", source = "viewerUuid")
    User toViewer(ViewProfileNotificationDto dto);

    @Mapping(target = "id", source = "profileOwnerId")
    @Mapping(target = "uuidId", source = "profileOwnerUuid")
    User toProfileOwner(ViewProfileNotificationDto dto);

}
