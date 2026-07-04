package com.spandev.dating.dto.moderation.video;

import com.spandev.dating.enums.moderation.ContentOperation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class ProcessVideoDto {

    @NotNull
    private UUID userUuid;

    @NotNull
    @NotBlank
    private String videoHash;

    @NotNull
    private ContentOperation operation;
}
