package com.spandev.dating.service.iface;

import com.spandev.dating.entity.User;
import com.spandev.dating.model.InteractionUserResponse;

public interface FetchFavoriteService {

    InteractionUserResponse handleFavoriteQuery(User currentUser);
}
