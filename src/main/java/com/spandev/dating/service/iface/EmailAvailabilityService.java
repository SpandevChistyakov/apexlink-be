package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;

public interface EmailAvailabilityService {

    ServerResponse<Void> emailAvailable(String email);
}
