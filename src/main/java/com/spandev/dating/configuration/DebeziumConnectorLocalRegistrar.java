package com.spandev.dating.configuration;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "debezium.connector.auto-register", havingValue = "true")
public class DebeziumConnectorLocalRegistrar {

    @Value("${debezium.connector.connect-url:http://localhost:8083}")
    private String connectUrl;

    @Value("${spring.datasource.username}")
    private String dbUser;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Value("${spring.datasource.url}")
    private String dbUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String CONNECTOR_NAME = "chat-outbox-connector";

    @PostConstruct
    public void registerConnector() {

        log.info("Local profile detected. Attempting to register Debezium connector...");

        try {
            waitForKafkaConnect();

            // Если коннектор существует — удаляем и создаём заново
            if (connectorExists()) {
                log.info("Debezium connector '{}' already exists, deleting and recreating...", CONNECTOR_NAME);
                restTemplate.delete(connectUrl + "/connectors/" + CONNECTOR_NAME);
                Thread.sleep(2000); // Ждём, пока удалится
            }

            // Создаём
            String configJson = buildConfigJson();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> request = new HttpEntity<>(configJson, headers);

            String response = restTemplate.postForObject(connectUrl + "/connectors", request, String.class);
            log.info("Debezium connector registered successfully");

        } catch (Exception e) {
            log.error("Failed to register Debezium connector. Is docker-compose running?", e);
        }
    }

    private void waitForKafkaConnect() {

        int maxAttempts = 12;
        for (int i = 0; i < maxAttempts; i++) {
            try {
                restTemplate.getForObject(connectUrl + "/connectors", String.class);
                log.info("Kafka Connect is ready");
                return;
            } catch (Exception e) {
                log.debug("Waiting for Kafka Connect... ({}/{})", i + 1, maxAttempts);
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
        log.warn("Kafka Connect not available after {} attempts", maxAttempts);
    }

    private boolean connectorExists() {

        try {
            restTemplate.getForObject(connectUrl + "/connectors/" + CONNECTOR_NAME, String.class);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private String buildConfigJson() {

        return """
                {
                  "name": "%s",
                  "config": {
                    "connector.class": "io.debezium.connector.postgresql.PostgresConnector",
                    "database.hostname": "apexlink-postgres",
                    "database.port": "5432",
                    "database.user": "%s",
                    "database.password": "%s",
                    "database.dbname": "%s",
                    "database.server.name": "dbserver1",
                    "topic.prefix": "dbserver1",
                    "schema.include.list": "v1",
                    "table.include.list": "v1.outbox_messages",
                    "plugin.name": "pgoutput",
                    "slot.name": "debezium_chat_outbox",
                    "publication.autocreate.mode": "filtered",
                    "transforms": "outbox",
                    "transforms.outbox.type": "io.debezium.transforms.outbox.EventRouter",
                    "transforms.outbox.table.field.event.id": "id",
                    "transforms.outbox.table.field.event.key": "aggregate_id",
                    "transforms.outbox.table.field.event.payload": "payload",
                    "transforms.outbox.route.by.field": "aggregate_type",
                    "transforms.outbox.route.topic.replacement": "chat.v1.events.${routedByValue}",
                    "value.converter": "org.apache.kafka.connect.json.JsonConverter",
                    "value.converter.schemas.enable": "false"
                  }
                }
                """.formatted(CONNECTOR_NAME, dbUser, dbPassword, dbUrl);
    }
}
