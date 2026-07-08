package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;

import java.util.UUID;

public interface ProfileViewService {

    boolean saveProfileView(ViewProfileNotificationDto viewProfileDto);

    Integer getUncheckedViewCnt(Long userId);

    ServerResponse<Void> handleNewView(User currentUser, UUID profileOwnerUuid);
}
