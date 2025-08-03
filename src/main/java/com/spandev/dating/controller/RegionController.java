package com.spandev.dating.controller;

import com.spandev.dating.entity.City;
import com.spandev.dating.service.iface.CityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/allocation")
@RequiredArgsConstructor
public class RegionController {

    private final CityService cityService;

    @GetMapping("/{subString}")
    public ResponseEntity<List<City>> getIlikeCities(@PathVariable String subString) {

        Optional<List<City>> optRes = cityService.findCitiesBySubString(subString);

        List<City> res =
                optRes.map(cities -> cities.size() > 10 ? cities.subList(0, 10) : cities)
                        .orElse(Collections.emptyList());

        return new ResponseEntity<>(res, HttpStatus.OK);
    }
}
