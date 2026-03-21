package com.spandev.dating.dto.like;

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

    private int iLike;

}