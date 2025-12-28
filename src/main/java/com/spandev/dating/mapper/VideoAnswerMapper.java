package com.spandev.dating.mapper;

import com.spandev.dating.dto.VideoAnswerDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.VideoAnswer;
import com.spandev.dating.enums.VideoAnswerType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import static com.spandev.dating.constant.Constants.SPRING;

@Mapper(componentModel = SPRING)
public interface VideoAnswerMapper {

    @Mapping(target = "url", ignore = true)
    @Mapping(target = "userUuid", source = "user", qualifiedByName = "mapUserUuid")
    @Mapping(target = "answerType", source = ".", qualifiedByName = "mapAnswerType")
    VideoAnswerDto toDto(VideoAnswer answer);

    @Named("mapUserUuid")
    default String mapUserUuid(User user) {

        return String.valueOf(user.getUuidId());
    }

    @Named("mapAnswerType")
    default int mapAnswerType(VideoAnswer answer) {

        return answer.getAnswerType().getId();
    }
}
