package com.spandev.dating.mapper;

import com.spandev.dating.configuration.CentralMapperConfig;
import com.spandev.dating.dto.ticket.UserTicketDto;
import com.spandev.dating.entity.ticket.ComplaintTicket;
import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.enums.ticket.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.UUID;

@Mapper(config = CentralMapperConfig.class)
public interface UserTicketMapper {

    @Mapping(target = "ticketType", source = ".", qualifiedByName = "mapToTicketType")
    @Mapping(target = "createdBy", source = ".", qualifiedByName = "mapToCreatedBy")
    @Mapping(target = "ticketStatus", source = ".", qualifiedByName = "mapToTicketStatus")
    @Mapping(target = "category", source = ".", qualifiedByName = "mapToCategory")
    @Mapping(target = "reportedUserUuid", source = ".", qualifiedByName = "mapToReportedUserUuid")
    @Mapping(target = "reportedContentType", source = ".", qualifiedByName = "mapToReportedContentType")
    UserTicketDto toDto(Ticket ticket);

    @Named("mapToTicketType")
    default String mapToTicketType(Ticket ticket) {

        return ticket.getTicketType().getName();
    }

    @Named("mapToCreatedBy")
    default UUID mapToCreatedBy(Ticket ticket) {

        return ticket.getCreatedBy().getUuidId();
    }

    @Named("mapToTicketStatus")
    default String mapToTicketStatus(Ticket ticket) {

        return TicketStatus.CLOSED.equals(ticket.getTicketStatus()) ? "closed" : "open";
    }

    @Named("mapToCategory")
    default String mapToCategory(Ticket ticket) {

        String category = "";

        if (TicketType.COMPLAINT.equals(ticket.getTicketType())) {

            if (ReportedContentType.PHOTO.equals(((ComplaintTicket) ticket).getReportedContentType())) {

                category = PhotoComplaintType.fromId(ticket.getCategory()).getName();
            } else if (ReportedContentType.MESSAGE.equals(((ComplaintTicket) ticket).getReportedContentType())) {

                category = MessageComplaintType.fromId(ticket.getCategory()).getName();
            } else {

                category = ProfileComplaintType.fromId(ticket.getCategory()).getName();
            }
        }

        return category;
    }

    @Named("mapToReportedUserUuid")
    default UUID mapToReportedUserUuid(Ticket ticket) {

        if (ticket instanceof ComplaintTicket) {
            return ((ComplaintTicket) ticket).getReportedUser().getUuidId();
        }
        return null;
    }

    @Named("mapToReportedContentType")
    default String mapToReportedContentType(Ticket ticket) {

        String contentType = "";

        if (TicketType.COMPLAINT.equals(ticket.getTicketType())) {

            if (ReportedContentType.PHOTO.equals(((ComplaintTicket) ticket).getReportedContentType())) {

                contentType = "photo";
            } else if (ReportedContentType.MESSAGE.equals(((ComplaintTicket) ticket).getReportedContentType())) {

                contentType = "message";
            } else {

                contentType = "profile";
            }
        }

        return contentType;
    }
}
