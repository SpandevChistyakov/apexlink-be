package com.spandev.dating.service.kafka.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.spandev.dating.enums.messages.InitiatorType;
import com.spandev.dating.enums.messages.MessageType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
@NoArgsConstructor
public class KafkaChatMessage {

    @JsonProperty("message_id")
    private Long id;

    @JsonProperty("recipient_id")
    private UUID recipient;

    @JsonProperty("initiator_id")
    private UUID initiator;

//    @JsonProperty("initiator_type")
//    private InitiatorType initiatorType;

    @JsonProperty("client_message_id")
    private UUID clientMessageId;

    private String content;

//    @JsonProperty("message_type")
//    private MessageType messageType;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("edited_at")
    private Instant editedAt;

    @JsonProperty("answer_to")
    private UUID answerTo;

    private boolean checked;
}