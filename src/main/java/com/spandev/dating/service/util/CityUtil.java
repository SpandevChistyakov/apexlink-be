package com.spandev.dating.service.util;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.service.iface.CityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CityUtil {

    private final CityService cityService;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RecoveryStatusCache recoveryStatusCache;

    public List<CityDto> findCitiesBySubString(String subString) {

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            log.warn("Флаг восстановления активен. Для поиска городов использую PG. Подстрока: {}", subString);
            return cityService.getCitiesBySubstring(subString);
        } else {

            try {

                return cityService.findCitiesBySubStringFromCache(subString);
            } catch (Exception e) {

                log.warn("Redis недоступен. Устанавливаю флаг восстановления в TRUE");
                recoveryRepository.setRecoveryStatus(true);

                log.warn("Redis недоступен. Для поиска городов использую PG. Подстрока: {}", subString);
                return cityService.getCitiesBySubstring(subString);
            }
        }
    }
}
