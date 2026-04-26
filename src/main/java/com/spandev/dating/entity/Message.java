package com.spandev.dating.entity;

import com.spandev.dating.enumConverter.InitiatorTypeConverter;
import com.spandev.dating.enumConverter.MessageTypeConverter;
import com.spandev.dating.enums.messages.InitiatorType;
import com.spandev.dating.enums.messages.MessageType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "messages", schema = "v1")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "messages_seq")
    @SequenceGenerator(name = "messages_seq", sequenceName = "v1.messages_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "initiator_id")
    private User initiator;

    @Column(name = "client_message_id", nullable = false, unique = true)
    private UUID clientMessageId;

    @Column(name = "initiator_type", nullable = false)
    @Convert(converter = InitiatorTypeConverter.class)
    private InitiatorType initiatorType;

    @Column(name = "content", nullable = false, length = 2000)
    private String content;

    @Column(name = "message_type", nullable = false)
    @Convert(converter = MessageTypeConverter.class)
    private MessageType messageType;

    @CreationTimestamp
    @Column(name = "created_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant createdAt;

    @Column(name = "edited_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant editedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "answer_to")
    private Message answerTo;

    @Column(name = "checked", nullable = false)
    private boolean checked;
}
