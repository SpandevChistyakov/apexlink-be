package com.spandev.dating.ws.iface;

import com.spandev.dating.events.BlockUserEvent;
import com.spandev.dating.events.UnblockUserEvent;
import com.spandev.dating.events.UserRestrictionEvent;

public interface RestrictionNotificationService {

    void sendNewRestrictionEvent(UserRestrictionEvent event);

    void sendUnblockUserEvent(UnblockUserEvent event);

    void sendBlockUserEvent(BlockUserEvent event);
}
