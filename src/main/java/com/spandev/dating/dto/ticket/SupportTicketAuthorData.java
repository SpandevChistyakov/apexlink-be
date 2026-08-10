package com.spandev.dating.dto.ticket;

import com.spandev.dating.dto.user.UserProfileDto;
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
public class SupportTicketAuthorData {

    private UserProfileDto user;

    private UserPhotoUrl photos;

    private long lockedAt;
}
