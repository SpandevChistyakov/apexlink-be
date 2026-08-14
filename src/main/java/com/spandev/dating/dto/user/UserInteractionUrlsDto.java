package com.spandev.dating.dto.user;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class UserInteractionUrlsDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String dt2x;

    private String dt3x;

    private String mb2x;

    private String mb3x;

    private String tm2x;
}