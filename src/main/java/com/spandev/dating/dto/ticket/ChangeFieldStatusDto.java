package com.spandev.dating.dto.ticket;

import com.spandev.dating.enums.UserField;
import com.spandev.dating.enums.moderation.BlockTextReason;
import com.spandev.dating.enums.moderation.Operation;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class ChangeFieldStatusDto {

    private UUID userUuid;

    private Operation operation;

    private UserField field;

    // поле обязательно при блокировке текста
    private BlockTextReason blockReason;

    // комментарий сотрудника при блокировке текста. Опционально
    private String staffComment;

    // блокируемый текст. С фронта приходит для сравнения с тем, что лежит в базе.
    // Во избежание ситуации, когда модератор получил текст для проверки, но до
    // блокировки модератором пользователь успел изменить текст
    private String text;
}
