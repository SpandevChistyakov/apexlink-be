package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireVerifiedAppUser;
import com.spandev.dating.dto.gift.PresentGiftDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.GiftService;
import com.spandev.dating.service.util.Status;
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
@RequestMapping("/api/gifts")
@RequiredArgsConstructor
public class GiftController {

    private final GiftService giftService;

    @PostMapping
    @RequireVerifiedAppUser
    public ResponseEntity<Status> presentGift(
            @RequestBody PresentGiftDto dto,
            @AuthenticationPrincipal User currentUser) {

        Status status = giftService.presentGift(dto, currentUser);

        return new ResponseEntity<>(status, HttpStatus.OK);
    }
}
