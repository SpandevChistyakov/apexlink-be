package com.spandev.dating.service.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class MapperUtil {

    private final ObjectMapper objectMapper;

    public <T> T objFromJsonString(String strObj, Class<T> tClass) {
        try {
            log.info("Deserializing string to {}", tClass.getSimpleName());
            return objectMapper.readValue(strObj, tClass);
        } catch (IOException e) {
            log.error("Failed to deserialize string: {}", strObj, e);
            throw new RuntimeException(e);
        }
    }

    public <T> String objToJsonString(T tObj) {
        try {
            log.info("Serializing {} to JSON", tObj.getClass().getSimpleName());
            return objectMapper.writeValueAsString(tObj);
        } catch (IOException e) {
            log.error("Failed to serialize {} to JSON", tObj.getClass().getSimpleName(), e);
            throw new RuntimeException(e);
        }
    }

    public String unwrapDebeziumString(String wrappedString) {
        if (wrappedString == null) return null;

        String trimmed = wrappedString.trim();
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
            try {
                return objectMapper.readValue(trimmed, String.class);
            } catch (IOException e) {
                log.error("Failed to unwrap Debezium string", e);
                throw new RuntimeException("Failed to unwrap Debezium string", e);
            }
        }
        return wrappedString;
    }
}