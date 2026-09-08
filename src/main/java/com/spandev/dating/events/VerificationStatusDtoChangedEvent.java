package com.spandev.dating.events;

import com.spandev.dating.dto.user.VerificationStatusDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class VerificationStatusDtoChangedEvent {

    private UUID userUuid;

    private VerificationStatusDto dto;
}
