package com.spandev.dating.dto.moderation;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.spandev.dating.enums.moderation.BlockTextReason;
import com.spandev.dating.enums.moderation.Operation;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class PendingItemDto {

    private Long moderationId;

    private String contentHash;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String userName;

    private UUID userUuid;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer userAge;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer gender;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String fieldName;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer fieldId;

    private String content;

    // reject, approve
    private String decision;

    private long lockedAt;

    // поле обязательно при блокировке текста
    private BlockTextReason blockReason;

    // комментарий сотрудника при блокировке текста. Опционально
    private String staffComment;
}
