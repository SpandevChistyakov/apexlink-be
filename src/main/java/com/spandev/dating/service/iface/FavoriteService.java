package com.spandev.dating.service.iface;

import com.spandev.dating.dto.favorite.FavoriteRequestDto;
import com.spandev.dating.dto.favorite.FavoriteResponseDto;
import com.spandev.dating.entity.User;

public interface FavoriteService {

    FavoriteResponseDto processFavorite(FavoriteRequestDto requestDto, User currentUser);

    Integer getFavoriteCnt(User currentUser);
}
