package com.spandev.dating.dto.like;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class WSLikeStatsDto {

    private int totalLikes;

    private int newLikes;

    private int totalMutualLikes;

    private int newMutualLikes;

    @JsonProperty("iLike") // без аннотации на фронт приходит ilike - маленькая буква
    private int iLike;

}