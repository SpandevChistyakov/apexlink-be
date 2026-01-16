package com.spandev.dating.mapper;

import com.spandev.dating.dto.user.UserSessionDto;
import com.spandev.dating.entity.UserSession;
import org.mapstruct.Mapper;

import static com.spandev.dating.constant.Constants.SPRING;

@Mapper(componentModel = SPRING)
public interface UserSessionMapper {

    UserSessionDto toDto(UserSession session);
}
