package com.spandev.dating.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaConsumerServiceImpl {

    @KafkaListener(
            topics = "my-topic",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeBytes(ConsumerRecord<String, byte[]> record, Acknowledgment ack) {

        try {
            String key = record.key();
            byte[] value = record.value();
            String topic = record.topic();
            int partition = record.partition();
            long offset = record.offset();

            log.info("Received message - Topic: {}, Partition: {}, Offset: {}, Key: {}, Size: {} bytes",
                    topic, partition, offset, key, value.length);

            // Обработка сообщения
            processMessage(value, key, topic);

            // Подтверждение обработки
            ack.acknowledge();
            log.debug("Acknowledged message from topic: {}, partition: {}", topic, partition);

        } catch (Exception e) {
            log.error("Error processing message from topic: {}, partition: {}",
                    record.topic(), record.partition(), e);
            // Можно добавить логику для dead letter queue
        }
    }

    // Потребитель с заголовками
    @KafkaListener(
            topics = "user-events",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeUserEvents(
            @Header(KafkaHeaders.RECEIVED_KEY) String key,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.RECEIVED_TIMESTAMP) long timestamp,
            @org.springframework.messaging.handler.annotation.Payload byte[] payload,
            Acknowledgment ack
    ) {

        try {
            log.info("User event - Topic: {}, Partition: {}, Key: {}, Timestamp: {}, Size: {} bytes",
                    topic, partition, key, timestamp, payload.length);


            ack.acknowledge();
        } catch (Exception e) {
            log.error("Error processing user event with key: {}", key, e);
        }
    }

    // Групповой потребитель (batch processing)
    @KafkaListener(
            topics = "batch-processing-topic",
            containerFactory = "batchKafkaListenerContainerFactory"
    )
    public void consumeBatchMessages(
            java.util.List<ConsumerRecord<String, byte[]>> records,
            Acknowledgment ack
    ) {

        log.info("Received batch of {} messages", records.size());

        try {
            for (ConsumerRecord<String, byte[]> record : records) {
                processMessage(record.value(), record.key(), record.topic());
            }

            ack.acknowledge();
            log.info("Successfully processed batch of {} messages", records.size());

        } catch (Exception e) {
            log.error("Error processing batch of {} messages", records.size(), e);
        }
    }

    private void processMessage(byte[] message, String key, String topic) {
        // Ваша логика обработки
        try {
            // Пример десериализации JSON
            // MyObject obj = objectMapper.readValue(message, MyObject.class);
            // businessLogic.process(obj);

            log.debug("Processed message with key: {} from topic: {}", key, topic);
        } catch (Exception e) {
            log.error("Error processing message with key: {}", key, e);
            throw new RuntimeException("Processing failed", e);
        }
    }

}