package com.spandev.dating.service.iface;

import com.spandev.dating.entity.User;

public interface ProfileViewService {

    boolean saveProfileView(User profileOwner, User viewer);

    Integer getUncheckedViewCnt(Long userId);
}
