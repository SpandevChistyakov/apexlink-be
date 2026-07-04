package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;

public interface UserRestrictionHistoryService {

    ServerResponse<Void> selfDelete(User currentUser, String password);
}
