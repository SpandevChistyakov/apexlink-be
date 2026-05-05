package com.spandev.dating.controller;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.FieldModerationStatsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.util.FieldModerationStatsUtil;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/moderation")
@RequiredArgsConstructor
public class UserModerateController {

    private final FieldModerationStatsUtil fieldModerationStatsUtil;

    @GetMapping("/fieldStats")
    public ResponseEntity<ServerResponse<FieldModerationStatsDto>> getStats(@AuthenticationPrincipal User currentUser) {

        ServerResponse<FieldModerationStatsDto> res = new ServerResponse<FieldModerationStatsDto>().setStatus(Status.SUCCESS);
        FieldModerationStatsDto dto = fieldModerationStatsUtil.getStats(currentUser.getUuidId());
        res.setPayload(dto);

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @PostMapping("/appeal/{fieldName}")
    public ResponseEntity<ServerResponse<Void>> fieldAppealRequest(
            @PathVariable String fieldName,
            @AuthenticationPrincipal User currentUser
    ) {
        fieldModerationStatsUtil.fieldAppealRequest(currentUser, fieldName);

        return new ResponseEntity<>(HttpStatus.OK);
    }

}
