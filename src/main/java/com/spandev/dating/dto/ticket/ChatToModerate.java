package com.spandev.dating.dto.ticket;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class ChatToModerate {

    @NotNull
    private UUID authorUuid;

    @NotNull
    private String authorName;

    @NotNull
    private UUID reportedUserUuid;

    private List<MessageDto> messages;
}
