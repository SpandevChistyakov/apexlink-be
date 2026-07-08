package com.spandev.dating.ws.iface;

import com.spandev.dating.events.UserRestrictionEvent;

public interface RestrictionNotificationService {

    void sendNewRestrictionEvent(UserRestrictionEvent event);
}
