package com.spandev.dating.entity.ticket;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@DiscriminatorValue("2")
public class SupportTicket extends Ticket {
}
