package com.spandev.dating.dto.moderation;

import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.moderation.Operation;
import com.spandev.dating.enums.moderation.RestrictionType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class UserRestrictionDto {

    @NotNull
    private UUID userUuid;

    @NotNull
    private Operation operation;

    private RestrictionType restrictionType;

    private DeletionReason reason;

    // комментарий сотрудника при блокировке пользователя. Опционально
    private String staffComment;
}
