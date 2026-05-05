package com.spandev.dating.controller;

import com.spandev.dating.adminService.iface.ModerationService;
import com.spandev.dating.annotation.RequireModerator;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.PendingTextDto;
import com.spandev.dating.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/moderate")
@RequiredArgsConstructor
public class StaffModerateController {

    private final ModerationService moderationService;

    @RequireModerator
    @GetMapping("/cnt")
    public ResponseEntity<ServerResponse<Integer>> getCntItemsToModerate(@AuthenticationPrincipal User currentUser) {

        ServerResponse<Integer> response = moderationService.getCntItemsToModerate();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @GetMapping("/text")
    public ResponseEntity<ServerResponse<PendingTextDto>> getTextToModerate(@AuthenticationPrincipal User currentUser) {

        ServerResponse<PendingTextDto> response = moderationService.getTextToModerate(currentUser);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @RequireModerator
    @PostMapping("/approveText")
    public ResponseEntity<ServerResponse<Void>> approveText(
            @RequestBody PendingTextDto text,
            @AuthenticationPrincipal User currentUser) {

        moderationService.approveText(text);
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
