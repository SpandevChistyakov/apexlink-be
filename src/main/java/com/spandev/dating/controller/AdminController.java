package com.spandev.dating.controller;

import com.spandev.dating.adminService.iface.StaffCreatorService;
import com.spandev.dating.annotation.RequireSuperAdmin;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.staffUser.StaffUserDto;
import com.spandev.dating.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final StaffCreatorService creatorService;

    @RequireSuperAdmin
    @PostMapping("/createStaffUser")
    public ResponseEntity<ServerResponse<Void>> createStaffUser(
            @RequestBody StaffUserDto userDto,
            @AuthenticationPrincipal User currentUser
    ) {

        creatorService.createStaffUser(userDto);

        return new ResponseEntity<>(HttpStatus.OK);
    }

}
