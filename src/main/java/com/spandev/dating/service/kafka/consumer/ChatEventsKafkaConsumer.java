package com.spandev.dating.service.kafka.consumer;

import com.spandev.dating.events.MessageEvent;
import com.spandev.dating.service.kafka.dto.KafkaChatMessage;
import com.spandev.dating.service.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.spandev.dating.constant.Constants.CHAT_MESSAGE_EVENTS_TOPIC;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatEventsKafkaConsumer {

    private final MapperUtil mapperUtil;

    private final ApplicationEventPublisher applicationEventPublisher;

    @KafkaListener(
            topics = CHAT_MESSAGE_EVENTS_TOPIC,
            containerFactory = "kafkaListenerStringContainerFactory"
    )
    @Transactional
    public void consumeNotification(ConsumerRecord<String, String> record, Acknowledgment ack) {

        try {
            String key = record.key();
            String value = record.value();

            String jsonToParse = mapperUtil.unwrapDebeziumString(value);

            KafkaChatMessage message = mapperUtil.objFromJsonString(jsonToParse, KafkaChatMessage.class);
            handleMessage(message);

            ack.acknowledge();

        } catch (Exception e) {
            log.error("Ошибка при обработке уведомления", e);
        }
    }

    private void handleMessage(KafkaChatMessage message) {

        MessageEvent newMsgEvent = new MessageEvent().setMessageData(message);
        applicationEventPublisher.publishEvent(newMsgEvent);
    }
}
