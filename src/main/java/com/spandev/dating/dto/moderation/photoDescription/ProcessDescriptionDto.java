package com.spandev.dating.dto.moderation.photoDescription;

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
}
