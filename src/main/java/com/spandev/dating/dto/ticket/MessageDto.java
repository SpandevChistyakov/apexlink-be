package com.spandev.dating.dto.ticket;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class MessageDto {

    private Long id;

    @NotNull
    private UUID recipientUuid;

    @NotNull
    private UUID initiatorUuid;

    private UUID clientMessageId;

    // актуальное состояние
    private String actualContent;

    // состояние на момент жалобы
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String complaintContent;

    private Instant createdAt;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Instant editedAt;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Instant deletedAt;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long answeredMessageId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private UUID answeredMessageClientId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String answeredContent;

    // сообщение, на которое пожаловались
    private boolean badMessage;
}
