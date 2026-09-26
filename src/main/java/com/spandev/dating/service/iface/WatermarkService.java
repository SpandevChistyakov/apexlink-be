package com.spandev.dating.service.iface;

import java.io.File;
import java.io.IOException;

public interface WatermarkService {

    boolean isWatermarkAvailable();

    String getServiceStatus();

    /**
     * Накладывает водяной знак на видео.
     * Работает с файлами, не с byte[] — защита от OOM.
     *
     * @param videoFile входной файл
     * @param position позиция водяного знака
     * @param opacity прозрачность (0.0 - 1.0)
     * @return выходной файл (вызывающий должен удалить после использования)
     */
    File addWatermark(File videoFile, String position, float opacity) throws IOException;

    /**
     * Накладывает водяной знак с дефолтными параметрами.
     */
    File addWatermark(File videoFile) throws IOException;
}