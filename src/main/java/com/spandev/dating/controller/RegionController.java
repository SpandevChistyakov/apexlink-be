package com.spandev.dating.controller;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.dto.RegionDto;
import com.spandev.dating.service.iface.CityService;
import com.spandev.dating.service.iface.RegionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/allocation")
@RequiredArgsConstructor
public class RegionController {

    private final CityService cityService;

    private final RegionService regionService;

    @GetMapping("/cities/{subString}")
    public ResponseEntity<List<CityDto>> getIlikeCities(@PathVariable String subString) {

        List<CityDto> res = cityService.findCitiesBySubString(subString);

        List<CityDto> resultList = res.size() > 30 ? res.subList(0, 30) : res;

        return new ResponseEntity<>(resultList, HttpStatus.OK);
    }

    @GetMapping("/regions/{subString}")
    public ResponseEntity<List<RegionDto>> getIlikeRegions(@PathVariable String subString) {

        List<RegionDto> res = regionService.findRegionsBySubString(subString);

        List<RegionDto> resultList = res.size() > 6 ? res.subList(0, 6) : res;

        return new ResponseEntity<>(resultList, HttpStatus.OK);
    }
}
