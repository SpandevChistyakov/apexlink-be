package com.spandev.dating.dto.moderation.photo;

import com.spandev.dating.enums.moderation.BlockPhotoReason;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class BlockPhotoDto {

    private Long photoId;

    // обязательное поле при блокировке фото
    private BlockPhotoReason blockReason;

    // комментарий сотрудника при блокировке фото. Опционально
    private String staffComment;
}
