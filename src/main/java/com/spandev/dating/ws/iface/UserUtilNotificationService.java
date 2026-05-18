package com.spandev.dating.ws.iface;

import java.util.UUID;

public interface UserUtilNotificationService {

    void sendVerifiedStatus(UUID userUuid, Boolean verified);
}
