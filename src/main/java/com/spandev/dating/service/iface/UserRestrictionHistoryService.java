package com.spandev.dating.service.iface;

import com.spandev.dating.entity.User;

public interface UserRestrictionHistoryService {

    void selfDelete(User currentUser, String password);
}
