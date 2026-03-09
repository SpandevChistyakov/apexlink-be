package com.spandev.dating.service.kafka.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaStringTemplate;

    private final ObjectMapper objectMapper;

    // ==================== СТРОКОВЫЕ МЕТОДЫ (JSON) ====================

    /**
     * Отправляет строковые данные в Kafka топик
     *
     * @param topic название топика
     * @param data  данные в виде строки
     * @return CompletableFuture с результатом отправки
     */
    public CompletableFuture<SendResult<String, String>> sendString(String topic, String data) {

        Assert.hasText(topic, "Топик не может быть пустым");
        Assert.hasText(data, "Данные не могут быть пустыми");

        log.debug("Отправка строкового сообщения в топик: {}, размер данных: {} символов",
                topic, data.length());

        return kafkaStringTemplate.send(topic, data)
                .thenApply(this::logStringSuccess)
                .whenComplete(this::logStringError);
    }

    // ==================== МЕТОДЫ ДЛЯ ОБЪЕКТОВ (JSON) ====================

    /**
     * Сериализует объект в JSON и отправляет как строку в Kafka топик
     *
     * @param topic  название топика
     * @param object объект для сериализации
     * @return CompletableFuture с результатом отправки
     */
    public CompletableFuture<SendResult<String, String>> sendObjectAsJson(String topic, Object object) {

        Assert.hasText(topic, "Топик не может быть пустым");
        Assert.notNull(object, "Объект не может быть null");

        log.debug("Сериализация объекта типа: {} в JSON для отправки в топик: {}",
                object.getClass().getSimpleName(), topic);

        try {
            String json = objectMapper.writeValueAsString(object);
            log.debug("Объект успешно сериализован, размер JSON: {} символов", json.length());
            return sendString(topic, json);
        } catch (JsonProcessingException e) {
            log.error("Ошибка при сериализации объекта типа: {} в JSON",
                    object.getClass().getSimpleName(), e);
            return CompletableFuture.failedFuture(
                    new RuntimeException("Ошибка сериализации объекта в JSON", e));
        }
    }

    // ==================== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ====================

    private SendResult<String, String> logStringSuccess(SendResult<String, String> result) {

        log.info("Строковое сообщение успешно отправлено в топик: {}, партиция: {}, смещение: {}",
                result.getRecordMetadata().topic(),
                result.getRecordMetadata().partition(),
                result.getRecordMetadata().offset());
        return result;
    }

    private void logStringError(SendResult<String, String> result, Throwable ex) {

        if (ex != null) {
            log.error("Ошибка при отправке строкового сообщения в топик", ex);
        }
    }
}