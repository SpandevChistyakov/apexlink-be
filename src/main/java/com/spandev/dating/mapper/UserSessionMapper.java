package com.spandev.dating.mapper;

import com.spandev.dating.configuration.CentralMapperConfig;
import com.spandev.dating.dto.user.UserSessionDto;
import com.spandev.dating.entity.UserSession;
import org.mapstruct.Mapper;

@Mapper(config = CentralMapperConfig.class)
public interface UserSessionMapper {

    UserSessionDto toDto(UserSession session);
}
