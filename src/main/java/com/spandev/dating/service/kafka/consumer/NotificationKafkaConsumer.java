package com.spandev.dating.service.kafka.consumer;

import com.spandev.dating.model.KafkaMessage;
import com.spandev.dating.ws.iface.WebSocketNotificationService;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;
import com.spandev.dating.service.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import static com.spandev.dating.constant.Constants.NOTIFICATION_EVENTS_TOPIC;
import static com.spandev.dating.constant.Constants.PROFILE_VIEW_EVENT;

/**
 * Consumer для топика с уведомлениями
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationKafkaConsumer {

    private final WebSocketNotificationService notificationService;

    private final MapperUtil mapperUtil;

    @KafkaListener(
            topics = NOTIFICATION_EVENTS_TOPIC,
            containerFactory = "kafkaListenerStringContainerFactory"
    )
    public void consumeNotification(ConsumerRecord<String, String> record, Acknowledgment ack) {

        try {
            String key = record.key();
            String value = record.value();

            KafkaMessage message = mapperUtil.objFromJsonString(value, KafkaMessage.class);
            handleMessage(message, key);

            ack.acknowledge();

        } catch (Exception e) {
            log.error("Ошибка при обработке уведомления", e);
        }
    }

    private void handleMessage(KafkaMessage message, String key) {

        if (message.getEvent().equals(PROFILE_VIEW_EVENT)) {

            ViewProfileNotificationDto dto = mapperUtil.objFromJsonString(message.getMessage(), ViewProfileNotificationDto.class);

            log.info("Получено уведомление с ключом: {}", key);
            notificationService.sendProfileViewNotification(dto);
        }
    }
}
