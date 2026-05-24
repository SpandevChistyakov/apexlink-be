package com.spandev.dating.dto.favorite;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class FavoriteResponseDto {

    // is user in favorite list
    @JsonProperty("inFavoriteList")
    private boolean inFavoriteList;

    @JsonProperty("favoriteCnt")
    private int favoriteCnt;
}
