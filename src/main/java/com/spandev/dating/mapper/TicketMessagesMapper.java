package com.spandev.dating.mapper;

import com.spandev.dating.configuration.CentralMapperConfig;
import com.spandev.dating.dto.ticket.TicketMessageDto;
import com.spandev.dating.entity.ticket.TicketMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

@Mapper(config = CentralMapperConfig.class)
public interface TicketMessagesMapper {

    @Mapping(target = "ticketUuid", source = ".", qualifiedByName = "mapToTicketUuid")
    @Mapping(target = "senderUuid", source = ".", qualifiedByName = "mapToSenderUuid")
    @Mapping(target = "senderName", source = ".", qualifiedByName = "mapToSenderName")
    TicketMessageDto toDto(TicketMessage msg);

    @Named("mapToTicketUuid")
    default UUID mapToTicketUuid(TicketMessage msg) {

        return msg.getTicket().getUuidId();
    }

    @Named("mapToSenderUuid")
    default UUID mapToSenderUuid(TicketMessage msg) {

        return msg.getSender().getUuidId();
    }

    @Named("mapToSenderName")
    default String mapToSenderName(TicketMessage msg) {

        return msg.getSender().getName();
    }
}
