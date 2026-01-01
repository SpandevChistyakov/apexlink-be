package com.spandev.dating.controller;

import com.spandev.dating.dto.gift.PresentGiftDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.iface.GiftService;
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
@RequestMapping("/gifts")
@RequiredArgsConstructor
public class GiftController {

    private final GiftService giftService;

    @PostMapping
    public ResponseEntity<Status> presentGift(
            @RequestBody PresentGiftDto dto,
            @AuthenticationPrincipal User currentUser) {

        Status status = giftService.presentGift(dto, currentUser.getEmail());

        return new ResponseEntity<>(status, HttpStatus.OK);
    }
}
