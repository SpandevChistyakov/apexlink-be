package com.spandev.dating.service.iface;

import com.spandev.dating.dto.like.LikeRequestDto;
import com.spandev.dating.dto.like.WSLikeStatsDto;
import com.spandev.dating.entity.User;

public interface LikeService {

    void processLike(LikeRequestDto requestDto, User currentUser);

    WSLikeStatsDto getLikeStats(User currentUser);
}
