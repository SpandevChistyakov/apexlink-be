package com.spandev.dating.ws.impl;

import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.repository.ModerationRepository;
import com.spandev.dating.ws.dto.PendingTextsCountPayload;
import com.spandev.dating.ws.iface.StaffNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class StaffNotificationServiceImpl implements StaffNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    private final ModerationRepository moderationRepository;

    private static final String PENDING_TEXTS_CNT = "/notificationTopic/staff/pendingTextsCnt";

    @Override
    public void sendNewPendingTextsCnt() {

        int count = moderationRepository.countByFinalStatusAndLockedByIsNull(FinalModerationStatus.PENDING);
        PendingTextsCountPayload payload = new PendingTextsCountPayload().setCount(count);

        log.debug("Отправка нового количества ожидающих текстов: {}", count);
        messagingTemplate.convertAndSend(PENDING_TEXTS_CNT, payload);
    }
}