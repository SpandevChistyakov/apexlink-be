package com.spandev.dating.service.impl;

import com.spandev.dating.dto.RegionDto;
import com.spandev.dating.entity.Area;
import com.spandev.dating.mapper.RegionMapper;
import com.spandev.dating.repository.AreaRepository;
import com.spandev.dating.service.iface.RegionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class RegionServiceImpl implements RegionService {

    private final AreaRepository areaRepository;

    private final RegionMapper regionMapper;

    @Override
    public List<RegionDto> findRegionsBySubString(String subString) {

        if (subString == null || subString.trim().isEmpty() || subString.length() > 50) {
            return Collections.emptyList();
        }

        // Разрешаем русские буквы, пробелы, дефисы и букву ё
        if (!subString.matches("^[а-яА-ЯёЁ\\s\\-]+$")) {
            return Collections.emptyList();
        }

        log.info("Поиск регионов по подстроке: {}", subString);

        while (subString.contains("  ")) {

            subString = subString.replace("  ", " ");
        }

        List<Area> res = areaRepository.findByNameContainingIgnoreCase(subString.trim());

        log.info("Найдено регионов: {}", res.size());

        return mapToRegionDto(res);
    }

    private List<RegionDto> mapToRegionDto(List<Area> regions) {

        List<RegionDto> list = new ArrayList<>();

        for (Area a : regions) {

            list.add(regionMapper.areaToRegionDto(a));
        }

        return list;
    }
}
