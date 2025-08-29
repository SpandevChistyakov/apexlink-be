package com.spandev.dating.controller;

import com.spandev.dating.dto.CityDto;
import com.spandev.dating.service.iface.CityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/allocation")
@RequiredArgsConstructor
public class RegionController {

    private final CityService cityService;

    @GetMapping("/{subString}")
    public ResponseEntity<List<CityDto>> getIlikeCities(@PathVariable String subString) {

        List<CityDto> res = cityService.findCitiesBySubString(subString);

        List<CityDto> resultList = res.size() > 10 ? res.subList(0, 10) : res;

        return new ResponseEntity<>(resultList, HttpStatus.OK);
    }
}
