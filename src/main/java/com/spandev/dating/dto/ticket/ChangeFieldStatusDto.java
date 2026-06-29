package com.spandev.dating.dto.ticket;

import com.spandev.dating.enums.UserField;
import com.spandev.dating.enums.moderation.ContentOperation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class ChangeFieldStatusDto {

    private UUID userUuid;

    private ContentOperation operation;

    private UserField field;

    private String text;
}
