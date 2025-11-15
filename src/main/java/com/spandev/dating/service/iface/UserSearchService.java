package com.spandev.dating.service.iface;

import com.spandev.dating.entity.User;
import com.spandev.dating.search.SearchFilters;
import com.spandev.dating.search.UserSearchResponse;

public interface UserSearchService {

    UserSearchResponse search(SearchFilters filters, String cursor, int size, User currentUser);
}
