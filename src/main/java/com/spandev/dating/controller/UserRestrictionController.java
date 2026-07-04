package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.UserRestrictionHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/restriction")
@RequiredArgsConstructor
public class UserRestrictionController {

    private final UserRestrictionHistoryService restrictionService;

    @RequireAppUser
    @DeleteMapping("/selfDelete")
    @Operation(description = "")
    public ResponseEntity<ServerResponse<Void>> deleteAccount(
            @AuthenticationPrincipal User currentUser,
            @RequestBody String password) {

        ServerResponse<Void> response = restrictionService.selfDelete(currentUser, password);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
