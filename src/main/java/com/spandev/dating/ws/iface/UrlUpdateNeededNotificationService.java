package com.spandev.dating.ws.iface;

import com.spandev.dating.entity.User;

public interface UrlUpdateNeededNotificationService {

    void sendNewUrls(User user);
}
