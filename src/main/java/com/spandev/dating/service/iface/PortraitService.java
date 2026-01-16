package com.spandev.dating.service.iface;

import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;

import java.util.UUID;

public interface PortraitService {

    ServerResponse<PortraitDto> updPortrait(UUID userUuid, PortraitDto portraitDto, User currentUser);
}
