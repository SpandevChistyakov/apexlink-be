package com.spandev.dating.service.kafka.consumer;

import com.spandev.dating.dto.photo.PhotoUploadedEventDto;
import com.spandev.dating.model.KafkaMessage;
import com.spandev.dating.service.iface.PhotoProcessingService;
import com.spandev.dating.service.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import static com.spandev.dating.constant.Constants.PHOTO_EVENTS_TOPIC;
import static com.spandev.dating.constant.Constants.PHOTO_UPLOADED_EVENT;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoEventsKafkaConsumer {

    private final MapperUtil mapperUtil;

    private final PhotoProcessingService photoProcessingService;

    @KafkaListener(
            topics = PHOTO_EVENTS_TOPIC,
            containerFactory = "kafkaListenerStringContainerFactory"
    )
    public void consume(ConsumerRecord<String, String> record, Acknowledgment ack) {

        try {
            String value = record.value();
            KafkaMessage message = mapperUtil.objFromJsonString(value, KafkaMessage.class);

            if (!PHOTO_UPLOADED_EVENT.equals(message.getEvent())) {
                log.debug("Пропускаю событие {} (не photo-uploaded)", message.getEvent());
                ack.acknowledge();
                return;
            }

            PhotoUploadedEventDto dto = mapperUtil.objFromJsonString(
                    message.getMessage(), PhotoUploadedEventDto.class);

            log.info("Получено событие photo.uploaded photoId={}", dto.getPhotoId());
            photoProcessingService.processUploadedPhoto(dto);
            ack.acknowledge();

        } catch (Exception e) {
            log.error("Ошибка обработки события из Kafka: {}", e.getMessage(), e);
            // Не ack'аем — пусть переобработается
        }
    }
}