package com.spandev.dating.dto.like;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class WSMutualLikeDto {

    private UUID fromUser;

    private UUID toUser;

}