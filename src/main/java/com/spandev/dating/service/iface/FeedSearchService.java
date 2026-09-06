package com.spandev.dating.service.iface;

import com.spandev.dating.entity.User;
import com.spandev.dating.search.UserSearchResponse;

public interface FeedSearchService {

    UserSearchResponse feedSearch(User currentUser);

    UserSearchResponse feedSearchForNotAuth();
}
