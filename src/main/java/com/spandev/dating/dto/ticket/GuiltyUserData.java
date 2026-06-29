package com.spandev.dating.dto.ticket;

import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.ticket.TicketType;
import com.spandev.dating.model.UserPhotoUrl;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class GuiltyUserData {

    private UserProfileDto user;

    private UserPhotoUrl photos;

    private String complaintType; // PHOTO, PROFILE

    private String category; // см. enums.ticket.ProfileComplaintType, enums.ticket.PhotoComplaintType

    private long lockedAt;
}
