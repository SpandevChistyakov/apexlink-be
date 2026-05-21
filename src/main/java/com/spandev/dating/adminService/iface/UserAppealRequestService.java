package com.spandev.dating.adminService.iface;

import com.spandev.dating.entity.User;

public interface UserAppealRequestService {

    void fieldAppealRequest(User currentUser, String fieldName);

    void photoDescriptionAppealRequest(User currentUser, Long photoId);

    void photoAppealRequest(User currentUser, Long photoId);

    void videoGreetingAppealRequest(User currentUser, Long videoId);
}
