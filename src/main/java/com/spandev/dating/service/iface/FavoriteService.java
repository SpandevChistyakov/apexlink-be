package com.spandev.dating.service.iface;

import com.spandev.dating.dto.favorite.FavoriteRequestDto;
import com.spandev.dating.entity.User;

public interface FavoriteService {

    Integer processFavorite(FavoriteRequestDto requestDto, User currentUser);
}
