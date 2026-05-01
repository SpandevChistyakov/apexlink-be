package com.spandev.dating.dto.user;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class ProfileFieldDto {

    private String field;

    private String content;
}
