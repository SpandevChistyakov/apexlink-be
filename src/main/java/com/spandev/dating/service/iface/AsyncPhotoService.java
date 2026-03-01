package com.spandev.dating.service.iface;

import java.util.UUID;

public interface AsyncPhotoService {

    void generateAndCacheVideoUrls(UUID userUuid);
}
