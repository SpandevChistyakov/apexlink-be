package com.spandev.dating.dto.moderation.photoDescription;

import com.spandev.dating.enums.moderation.BlockPhotoDescriptionReason;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class ProcessDescriptionDto {

    private Long photoId;

    private String content;

    private String operation;

    // обязательное поле при блокировке описания
    private BlockPhotoDescriptionReason blockReason;

    // комментарий сотрудника при блокировке описания фото. Опционально
    private String staffComment;
}
