package com.spandev.dating.service.iface;

import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;

public interface ProfileViewService {

    boolean saveProfileView(ViewProfileNotificationDto viewProfileDto);

    Integer getUncheckedViewCnt(Long userId);
}
