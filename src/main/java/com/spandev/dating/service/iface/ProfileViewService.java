package com.spandev.dating.service.iface;

import com.spandev.dating.entity.User;

import java.util.UUID;

public interface ProfileViewService {

    void saveProfileView(User profileOwner, User viewer);

    Integer getUncheckedViewCnt(UUID userUuid);
}
