package com.spandev.dating.events.ticket;

import com.spandev.dating.entity.User;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class PersonalTicketQueueEvent {

    private User staffUser;

    private int personalTicketCnt;
}
