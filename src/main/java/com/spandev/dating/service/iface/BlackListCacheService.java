package com.spandev.dating.service.iface;

import com.spandev.dating.entity.User;

import java.util.List;
import java.util.UUID;

public interface BlackListCacheService {

    List<UUID> getUserBlackListInit(User user);

    List<UUID> getUserBlackListTarget(User user);

    void evictUserBlackListInit(User user);

    void evictUserBlackListTarget(User user);
}
