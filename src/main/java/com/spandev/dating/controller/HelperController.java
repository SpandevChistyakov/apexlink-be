package com.spandev.dating.controller;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.spandev.dating.entity.City;
import com.spandev.dating.repository.CityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@Controller
@Slf4j
@RequiredArgsConstructor
public class HelperController {

    private final CityRepository cityRepository;

    @GetMapping("/citiesUpload")
    @Transactional
    public void pushCitesData() {

        Path citiesPath = Path.of("/home/spandev/Works/Java/projects/dating/src/main/resources/geo/pb_city.json");
        Path areaPath = Path.of("/home/spandev/Works/Java/projects/dating/src/main/resources/geo/pb_area.json");
        Path regionPath = Path.of("/home/spandev/Works/Java/projects/dating/src/main/resources/geo/pb_rajon.json");

        try {

            String citiesStr = Files.readString(citiesPath, StandardCharsets.UTF_8);
            String areasStr = Files.readString(areaPath, StandardCharsets.UTF_8);
            String regionsStr = Files.readString(regionPath, StandardCharsets.UTF_8);


            Gson gson = new Gson();
            Type listType = new TypeToken<List<Map<String, Object>>>() {
            }.getType();

            List<Map<String, Object>> cities = gson.fromJson(citiesStr, listType);
            List<Map<String, Object>> areas = gson.fromJson(areasStr, listType);
            List<Map<String, Object>> regions = gson.fromJson(regionsStr, listType);

            for (int i = 0; i < cities.size(); i++) {

                String areaId = cities.get(i).get("area").toString();
                String area = null;
                String okrug = null;

                for (int j = 0; j < areas.size(); j++) {

                    String id = areas.get(j).get("id").toString();
                    if (id.equals(areaId)) {

                        area = areas.get(j).get("name").toString();
                        okrug = areas.get(j).get("okrug").toString();

//                        log.info("Area: {}", area);
//                        log.info("Okrug: {}", okrug);

                        break;
                    }
                }

                String regionId = cities.get(i).get("rajon").toString();
//                log.info("regionId: {}", regionId.equals("0"));
                String region = null;

                if (!regionId.equals("0"))
                    for (int k = 0; k < regions.size(); k++) {
//                    log.info("RegionK: {}", k);
                        String id = regions.get(k).get("id").toString();
                        if (id.equals(regionId)) {
//                            log.info("RegionId: {}", regionId);
                            region = regions.get(k).get("name").toString();

//                            log.info("Region: {}", region);

                            break;
                        }
                    }

//                log.info("id: {}", Long.parseLong(cities.get(i).get("id").toString()));
//                log.info("name: {}", cities.get(i).get("name").toString());
//                log.info("area: {}", area);
//                log.info("okrug: {}", okrug);
//                log.info("region: {}", region);
//                log.info("country: {}", cities.get(i).get("country").toString());

                City c = new City()
                        .setSourceId(Long.parseLong(cities.get(i).get("id").toString()))
                        .setName(cities.get(i).get("name").toString())
                        .setArea(area)
                        .setOkrug(okrug)
                        .setRegion(region)
                        .setCountry(cities.get(i).get("country").toString());

                cityRepository.save(c);

                log.info("{}. Загризил city. Name: {}, area: {}, okrug: {}, region: {}", i, c.getName(), c.getArea(), c.getOkrug(), c.getRegion());
            }
        } catch (

                IOException e) {
            e.printStackTrace();
        }
    }
}
