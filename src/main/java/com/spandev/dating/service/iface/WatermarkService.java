package com.spandev.dating.service.iface;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

public interface WatermarkService {

    /**
     * Добавить водяной знак к видео с указанными параметрами
     */
    MultipartFile addWatermark(MultipartFile videoFile, String position, float opacity) throws IOException;

    /**
     * Добавить водяной знак с параметрами по умолчанию
     */
    MultipartFile addWatermark(MultipartFile videoFile) throws IOException;

    /**
     * Проверить доступность сервиса водяных знаков
     */
    boolean isWatermarkAvailable();

    /**
     * Получить статус сервиса для отладки
     */
    String getServiceStatus();
}