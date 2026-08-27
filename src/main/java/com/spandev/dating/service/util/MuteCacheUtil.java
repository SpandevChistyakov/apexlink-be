package com.spandev.dating.service.util;

import com.spandev.dating.dto.ChatMuteDto;
import com.spandev.dating.entity.MuteInterval;
import com.spandev.dating.repository.MuteIntervalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class MuteCacheUtil {

    private final MuteIntervalRepository muteIntervalRepository;

    @Cacheable(value = "chatMuteInterval", key = "#userUuid")
    public List<ChatMuteDto> getMuteUntil(UUID userUuid) {

        log.info("ChatMuteInterval. Cache miss for key: {}", userUuid);
        return fetchFromDB(userUuid);
    }

    @Transactional(readOnly = true)
    public List<ChatMuteDto> fetchFromDB(UUID userUuid) {

        List<ChatMuteDto> resList = new ArrayList<>();
        List<MuteInterval> intervals = muteIntervalRepository.findByUser(userUuid);

        if (intervals.isEmpty()) {
            return Collections.emptyList();
        }

        for (MuteInterval interval : intervals) {

            UUID chatMateUuid = interval.getChatMate().getUuidId();
            ChatMuteDto dto = new ChatMuteDto().setChatId(chatMateUuid);
            if (interval.getMuteUntil() == null) {

                dto.setMuteUntil(0L);
            } else if (interval.getMuteUntil().isBefore(Instant.now())) {

                dto.setMuteUntil(-1L);
            } else if (interval.getMuteUntil().isAfter(Instant.now())) {

                dto.setMuteUntil(interval.getMuteUntil().toEpochMilli());
            }

            resList.add(dto);
        }

        return resList;
    }

    @CacheEvict(value = "chatMuteInterval", key = "#userUuid")
    public void evictMuteChatUntilCache(UUID userUuid) {

        log.debug("Кэш chatMuteInterval инвалидирован для ключа: {}", userUuid);
    }
}
