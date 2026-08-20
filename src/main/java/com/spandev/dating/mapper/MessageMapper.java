package com.spandev.dating.mapper;

import com.spandev.dating.configuration.CentralMapperConfig;
import com.spandev.dating.dto.messages.AnsweredMessageDto;
import com.spandev.dating.dto.messages.ChatMessageDto;
import com.spandev.dating.entity.Message;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

@Mapper(config = CentralMapperConfig.class)
public interface MessageMapper {

    @Mapping(target = "sender", source = ".", qualifiedByName = "mapSender")
    @Mapping(target = "answerToClientMessageId", source = ".", qualifiedByName = "mapATCMI")
    @Mapping(target = "answerToContent", source = ".", qualifiedByName = "mapATC")
    @Mapping(target = "answeredMessage", source = ".", qualifiedByName = "mapToAnsweredMsg")
    ChatMessageDto toDto(Message message);

    @Named("mapSender")
    default UUID mapSender(Message message) {

        return message.getInitiator().getUuidId();
    }

    @Named("mapATCMI")
    default UUID mapATCMI(Message message) {

        if (message.getAnswerTo() == null) return null;
        return message.getAnswerTo().getClientMessageId();
    }

    @Named("mapATC")
    default String mapATC(Message message) {

        if (message.getAnswerTo() == null) return null;
        return message.getAnswerTo().getContent();
    }

    @Named("mapToAnsweredMsg")
    default AnsweredMessageDto mapToAnsweredMsg(Message message) {

        if (message.getAnswerTo() == null) return null;
        return new AnsweredMessageDto();
    }
}
