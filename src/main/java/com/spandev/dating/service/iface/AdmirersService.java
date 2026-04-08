package com.spandev.dating.service.iface;

import com.spandev.dating.entity.User;
import com.spandev.dating.model.InteractionUserResponse;

public interface AdmirersService {

    InteractionUserResponse handleAdmirersQuery(User currentUser, int cursor, int pageSize);
}
