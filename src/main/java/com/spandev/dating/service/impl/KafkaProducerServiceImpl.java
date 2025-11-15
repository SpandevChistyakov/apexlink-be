package com.spandev.dating.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaProducerServiceImpl {

    private final KafkaTemplate<String, byte[]> kafkaTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void sendBytes(String topic, byte[] data) {

        kafkaTemplate.send(topic, data)
                .thenAccept(result ->
                        log.info("Message sent to topic: {}, partition: {}",
                                topic, result.getRecordMetadata().partition()))
                .exceptionally(ex -> {
                    log.error("Failed to send message to topic: {}", topic, ex);
                    return null;
                });
    }

    public void sendBytesWithKey(String topic, String key, byte[] data) {

        kafkaTemplate.send(topic, key, data)
                .thenAccept(result ->
                        log.info("Message with key {} sent to topic: {}, partition: {}",
                                key, topic, result.getRecordMetadata().partition()))
                .exceptionally(ex -> {
                    log.error("Failed to send message with key: {} to topic: {}", key, topic, ex);
                    return null;
                });
    }

    public void sendObjectAsJson(String topic, Object object) {

        try {
            byte[] jsonBytes = objectMapper.writeValueAsBytes(object);
            sendBytes(topic, jsonBytes);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize object", e);
        }
    }
}
