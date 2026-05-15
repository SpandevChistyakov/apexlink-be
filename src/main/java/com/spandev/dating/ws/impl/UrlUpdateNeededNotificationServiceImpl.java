package com.spandev.dating.ws.impl;

import com.spandev.dating.entity.User;
import com.spandev.dating.ws.iface.UrlUpdateNeededNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UrlUpdateNeededNotificationServiceImpl implements UrlUpdateNeededNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    private static final String URL_UPDATE_NEEDED = "/notificationTopic/user/%s/urlUpdateNeeded";

    @Override
    public void sendNewUrls(User user) {

        String topic = String.format(URL_UPDATE_NEEDED, user.getUuidId());
        messagingTemplate.convertAndSend(topic, "u have to update urls, bro...");
    }
}
