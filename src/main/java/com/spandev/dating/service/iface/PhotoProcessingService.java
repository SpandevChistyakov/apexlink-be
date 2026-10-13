package com.spandev.dating.service.iface;

import com.spandev.dating.dto.photo.PhotoUploadedEventDto;

public interface PhotoProcessingService {

    void processUploadedPhoto(PhotoUploadedEventDto event);
}