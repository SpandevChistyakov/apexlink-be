package com.spandev.dating.service.kafka.consumer;

import com.spandev.dating.service.iface.WebSocketNotificationService;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;
import com.spandev.dating.service.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import static com.spandev.dating.constant.Constants.NOTIFICATION_TOPIC;

/**
 * Consumer для топика с уведомлениями
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationKafkaConsumer {

    private final WebSocketNotificationService notificationService;

    private final MapperUtil<ViewProfileNotificationDto> mapperUtil;

    @KafkaListener(
            topics = NOTIFICATION_TOPIC,
            containerFactory = "kafkaListenerStringContainerFactory"
    )
    public void consumeNotification(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            String key = record.key();
            String value = record.value();
            ViewProfileNotificationDto dto = mapperUtil.readJsonFromString(value, ViewProfileNotificationDto.class);

            log.info("Получено уведомление с ключом: {}", key);
            notificationService.sendProfileViewNotification(dto);

            ack.acknowledge();

        } catch (Exception e) {
            log.error("Ошибка при обработке уведомления", e);
        }
    }
}
