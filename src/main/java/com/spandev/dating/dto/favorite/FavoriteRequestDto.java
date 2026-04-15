package com.spandev.dating.dto.favorite;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class FavoriteRequestDto {

    private UUID userUuid;

    private UUID targetUserUuid;

    private String eventType;
}
