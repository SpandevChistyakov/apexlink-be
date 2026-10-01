package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireAppUser;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.UserRestrictionHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/restriction")
@RequiredArgsConstructor
public class UserRestrictionController {

    private final UserRestrictionHistoryService restrictionService;

    @RequireAppUser
    @DeleteMapping("/selfDelete")
    @ResponseStatus(HttpStatus.OK)
    @Operation(description = "")
    public void deleteAccount(
            @AuthenticationPrincipal User currentUser,
            @RequestBody String password) {

        restrictionService.selfDelete(currentUser, password);
    }
}
