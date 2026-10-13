package com.spandev.dating.service.iface;

import com.spandev.dating.dto.photo.FaceBox;
import com.spandev.dating.enums.PhotoCropVariant;

public interface ImageProcessingService {

    /**
     * Обрабатывает исходное изображение, возвращает byte[] в webp-формате.
     *
     * @param sourceBytes исходные байты (jpg/png/webp)
     * @param variant     параметры варианта кропа
     * @param faceBox     опционально — область лица в пикселях исходника; null = center-crop
     * @return webp-байты готового кропа
     */
    byte[] process(byte[] sourceBytes, PhotoCropVariant variant, FaceBox faceBox);
}