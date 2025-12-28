package com.spandev.dating.service.iface;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface AsyncPhotoService {

    CompletableFuture<Void> generateAndCachePhotoUrls(UUID userUuid);

    CompletableFuture<Void> generateAndCacheVideoUrls(UUID userUuid);
}
