package com.spandev.dating.dto.ticket;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class SupportTicketsCountDto {

    private int commonQueue;

    private int personalQueue;
}
