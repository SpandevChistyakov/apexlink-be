package com.spandev.dating.service.impl;

import com.spandev.dating.entity.User;
import com.spandev.dating.repository.BlackListRepository;
import com.spandev.dating.service.iface.BlackListCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class BlackListCacheServiceImpl implements BlackListCacheService {

    private final BlackListRepository blackListRepository;

    private final RedisTemplate<String, String> redisTemplate;

    @Override
    @Transactional
    public List<UUID> getUserBlackListInit(User user) {

        return List.of();
    }

    @Override
    public List<UUID> getUserBlackListTarget(User user) {

        return List.of();
    }

    @Override
    public void evictUserBlackListInit(User user) {

    }

    @Override
    public void evictUserBlackListTarget(User user) {

    }
}
