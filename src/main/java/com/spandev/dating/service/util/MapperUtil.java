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

            log.info("Хочу сериализовать строку в объект {}", tClass);
            return objectMapper.readValue(strObj, tClass);
        } catch (IOException e) {

            log.error("Не могу получить объект из {}", strObj);
            throw new RuntimeException(e);
        }
    }

    public <T> String objToJsonString(T tObj) {

        try {

            log.info("Хочу сериализовать объект в JSON класса {}", tObj.getClass().getSimpleName());
            return objectMapper.writeValueAsString(tObj);
        } catch (IOException e) {

            log.error("Не могу получить JSON из объекта {}", tObj.getClass().getSimpleName());
            throw new RuntimeException(e);
        }
    }
}
