package com.spandev.dating.service.iface;

import com.spandev.dating.dto.PortraitDto;
import com.spandev.dating.service.Status;

public interface PortraitService {

    Status updPortrait(Long userId, PortraitDto portraitDto);
}
