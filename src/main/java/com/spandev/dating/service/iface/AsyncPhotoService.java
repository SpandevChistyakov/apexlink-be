package com.spandev.dating.service.iface;

import java.util.UUID;

public interface AsyncPhotoService {

    void generateAndCachePhotoUrls(UUID userUuid);

    void generateAndCacheVideoUrls(UUID userUuid);
}
