package com.spandev.dating.controller;

import com.spandev.dating.dto.StatusDto;
import com.spandev.dating.enums.ReadinessStatuses;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/statuses")
public class StatusController {

    @GetMapping
    public List<StatusDto> getAllStatuses() {

        return Arrays.stream(ReadinessStatuses.values())
//                .filter(status -> status != Status.NA)
                .map(StatusDto::fromEnum)
                .collect(Collectors.toList());
    }

    @GetMapping("/offline")
    public List<StatusDto> getOfflineStatuses() {

        return Arrays.stream(ReadinessStatuses.values())
                .filter(ReadinessStatuses::isOfflineContext)
                .filter(status -> status != ReadinessStatuses.NA)
                .map(StatusDto::fromEnum)
                .collect(Collectors.toList());
    }

    @GetMapping("/online")
    public List<StatusDto> getOnlineStatuses() {

        return Arrays.stream(ReadinessStatuses.values())
                .filter(status -> !status.isOfflineContext())
                .filter(status -> status != ReadinessStatuses.NA)
                .map(StatusDto::fromEnum)
                .collect(Collectors.toList());
    }
}