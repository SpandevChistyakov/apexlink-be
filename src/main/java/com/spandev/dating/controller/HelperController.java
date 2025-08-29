//package com.spandev.dating.controller;
//
//import com.google.gson.Gson;
//import com.google.gson.reflect.TypeToken;
//import com.spandev.dating.entity.Area;
//import com.spandev.dating.entity.City;
//import com.spandev.dating.repository.AreaRepository;
//import com.spandev.dating.repository.CityRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Controller;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.bind.annotation.GetMapping;
//
//import java.io.IOException;
//import java.lang.reflect.Type;
//import java.nio.charset.StandardCharsets;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.List;
//import java.util.Map;
//
//@Controller
//@Slf4j
//@RequiredArgsConstructor
//public class HelperController {
//
//    private final CityRepository cityRepository;
//
//    private final AreaRepository areaRepository;
//
//    @GetMapping("/citiesUpload")
//    @Transactional
//    public void pushCitesData() throws IOException {
//
//        Path citiesPath = Path.of("/home/spandev/Works/Java/projects/dating/src/main/resources/geo/pb_city.json");
//        Path areaPath = Path.of("/home/spandev/Works/Java/projects/dating/src/main/resources/geo/pb_area.json");
//
//        String citiesStr = Files.readString(citiesPath, StandardCharsets.UTF_8);
//        String areasStr = Files.readString(areaPath, StandardCharsets.UTF_8);
//
//        Gson gson = new Gson();
//        Type listType = new TypeToken<List<Map<String, Object>>>() {
//        }.getType();
//
//        List<Map<String, Object>> cities = gson.fromJson(citiesStr, listType);
//        List<Map<String, Object>> areas = gson.fromJson(areasStr, listType);
//
////        for (Map<String, Object> area : areas) {
////
////            Area a =
////                    new Area()
////                            .setSourceId(Long.parseLong(area.get("id").toString()))
////                            .setName((String) area.get("name"))
////                            .setOkrug((String) area.get("okrug"))
////                            .setCountry((String) area.get("country"));
////
////            areaRepository.save(a);
////        }
//
//        for (Map<String, Object> city : cities) {
//
//            Area a = areaRepository.findBySourceId(Long.parseLong(city.get("area").toString()));
//
//            City c =
//                    new City()
//                            .setSourceId(Long.parseLong(city.get("id").toString()))
//                            .setName((String) city.get("name"))
//                            .setArea(a);
//
//            cityRepository.save(c);
//        }
//    }
//}
