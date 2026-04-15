package com.spandev.dating.scheduler;

import com.spandev.dating.entity.cacheRecovery.CacheableRecovery;
import com.spandev.dating.entity.cacheRecovery.RedisTemplateRecovery;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.CacheableRecoveryRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.scheduler.util.SchedulerUtil;
import com.spandev.dating.service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Планировщик восстановления кэша после падения Redis.
 * <p>
 * При падении Redis все операции (лайки, инвалидации кэша) сохраняются в PG.
 * Когда Redis снова доступен, этот шедулер восстанавливает данные:
 * - лайки и другие операции RedisTemplate
 * - инвалидации @Cacheable
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CacheRecovery {

    private final RedisTemplateRecoveryRepository templateRecoveryRepository;

    private final CacheableRecoveryRepository cacheableRecoveryRepository;

    private final RedisTemplate<String, String> redisTemplate;

    private final CacheUtil cacheUtil;

    private final SchedulerUtil schedulerUtil;

    private final RecoveryStatusCache recoveryStatusCache;

    /**
     * Запускается каждые 30 секунд.
     * <p>
     * Алгоритм:
     * 1. Проверяем доступность Redis
     * 2. Проверяем флаг восстановления (есть ли необработанные записи)
     * 3. Забираем пачки по 500 записей из каждой таблицы
     * 4. Обрабатываем их (восстанавливаем в Redis или инвалидируем кэш)
     * 5. Если таблицы пусты — снимаем флаг восстановления
     */
    @Scheduled(fixedDelay = 30000)
    public void startCacheRecovery() {

        log.debug("Запускаю восстановление кэша, время: {}", new Date());

        if (!schedulerUtil.isRedisAvailable()) {
            log.debug("Redis недоступен, пропускаем восстановление");
            return;
        }

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (!recoveryInProgress) {
            log.debug("Восстановление кэша не требуется");
            return;
        }

        List<RedisTemplateRecovery> templateOps = templateRecoveryRepository.findFirst500ByOrderByIdAsc();
        if (!templateOps.isEmpty()) {
            handleRedisTemplateRecovery(templateOps);
        }

        List<CacheableRecovery> cacheableOps = cacheableRecoveryRepository.findFirst500ByOrderByIdAsc();
        if (!cacheableOps.isEmpty()) {
            handleCacheableRecovery(cacheableOps);
        }

        // Проверяем, не опустели ли таблицы ПОСЛЕ обработки
        boolean templateEmpty = templateRecoveryRepository.count() == 0;
        boolean cacheableEmpty = cacheableRecoveryRepository.count() == 0;

        if (templateEmpty && cacheableEmpty) {
            templateRecoveryRepository.setRecoveryStatus(false);
            log.info("Восстановление завершено, флаг сброшен в false");
        }
    }

    /**
     * Восстанавливает операции RedisTemplate:
     * - удаление ключей (delete)
     * - добавление в Set (add)
     * - удаление из Set (remove)
     * <p>
     * После успешной обработки запись удаляется из таблицы.
     * При ошибке запись остается для следующей попытки.
     */
    private void handleRedisTemplateRecovery(List<RedisTemplateRecovery> recoveries) {

        for (RedisTemplateRecovery recovery : recoveries) {
            try {
                String opsFor = recovery.getOpsFor();
                String operation = recovery.getOperation();
                String key = recovery.getCacheKey();
                String value = recovery.getCacheValue();

                // Операция удаления ключа (независимо от типа)
                if ("delete".equals(operation) &&
                        ("n/a".equals(opsFor) || "hash".equals(opsFor))) {
                    redisTemplate.delete(key);
                }
                // Операции с Set
                else if ("set".equals(opsFor)) {
                    if ("add".equals(operation)) {
                        redisTemplate.opsForSet().add(key, value);
                    } else if ("remove".equals(operation)) {
                        redisTemplate.opsForSet().remove(key, value);
                    }
                }
            } catch (Exception e) {
                log.error("Не удалось восстановить операцию RedisTemplate: {}", recovery.getId(), e);
                continue;
            }
            templateRecoveryRepository.delete(recovery);
        }

        // Чистим статистику лайков после падения
        for (RedisTemplateRecovery recovery : recoveries) {

            int fromIndex = recovery.getCacheKey().lastIndexOf(":") + 1;
            String strUuid = recovery.getCacheKey().substring(fromIndex);
            UUID uuid = UUID.fromString(strUuid);

            cacheUtil.invalidateStatsCache(uuid);
        }
    }

    /**
     * Восстанавливает инвалидации @Cacheable:
     * - profile — сброс кэша профиля пользователя
     * - interactionUrls — сброс кэша URL для галереи
     * <p>
     * После успешной обработки запись удаляется из таблицы.
     * При ошибке запись остается для следующей попытки.
     */
    private void handleCacheableRecovery(List<CacheableRecovery> recoveries) {

        for (CacheableRecovery recovery : recoveries) {
            try {
                if ("profile".equals(recovery.getCacheName())) {
                    cacheUtil.evictProfileCache(UUID.fromString(recovery.getCacheKey()));
                } else if ("interactionUrls".equals(recovery.getCacheName())) {
                    cacheUtil.evictPreviewGalleryUrls(recovery.getCacheKey());
                }
            } catch (Exception e) {
                log.error("Не удалось восстановить инвалидацию кэша: {}", recovery.getId(), e);
                continue; // Не удаляем запись — попробуем в следующий раз
            }
            cacheableRecoveryRepository.delete(recovery);
        }
    }
}