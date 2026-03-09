package com.spandev.dating.service.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class MapperUtil<T> {

    private final ObjectMapper objectMapper;

    public T readJsonFromString(String strObj, Class<T> tClass) {

        try {

            log.info("Хочу сериализовать строку в JSON класса {}", tClass);
            return objectMapper.readValue(strObj, tClass);
        } catch (IOException e) {

            log.error("Не могу получить JSON из строки {}", strObj);
            throw new RuntimeException(e);
        }
    }
}
