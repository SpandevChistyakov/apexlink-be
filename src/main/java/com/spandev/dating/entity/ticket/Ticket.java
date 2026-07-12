package com.spandev.dating.entity.ticket;

import com.spandev.dating.converter.TicketStatusConverter;
import com.spandev.dating.converter.TicketTypeConverter;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.ticket.TicketStatus;
import com.spandev.dating.enums.ticket.TicketType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "tickets", schema = "v1")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "ticket_type", discriminatorType = DiscriminatorType.INTEGER)
public abstract class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ticket_seq")
    @SequenceGenerator(name = "ticket_seq", sequenceName = "v1.ticket_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "uuid_id", nullable = false)
    private UUID uuidId;

    @Column(name = "ticket_type", insertable = false, updatable = false)
    @Convert(converter = TicketTypeConverter.class)
    private TicketType ticketType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "created_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant createdAt;

    @Column(name = "ticket_status", nullable = false)
    @Convert(converter = TicketStatusConverter.class)
    private TicketStatus ticketStatus;

    @Column(name = "category", nullable = false)
    private Integer category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    @Column(name = "locked_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant lockedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locked_by")
    private User lockedBy;

    @Column(name = "closed_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant closedAt;

    @Column(name = "updated_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {

        createdAt = Instant.now();
        updatedAt = Instant.now();
        if (ticketStatus == null) {
            ticketStatus = TicketStatus.OPEN;
        }
    }

    @PreUpdate
    protected void onUpdate() {

        updatedAt = Instant.now();
    }
}
