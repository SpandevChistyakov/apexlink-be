package com.spandev.dating.controller;

import com.spandev.dating.dto.gift.PresentGiftDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.Status;
import com.spandev.dating.service.iface.FileService;
import com.spandev.dating.service.iface.GiftService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

@Slf4j
@RestController
@RequestMapping("/gifts")
@RequiredArgsConstructor
public class GiftController {

    private final GiftService giftService;

    @PostMapping
    public ResponseEntity<Status> presentGift(@RequestBody PresentGiftDto dto, Principal principal) {

        String currentUserLogin = ((User) ((UsernamePasswordAuthenticationToken) principal).getPrincipal()).getEmail();

        Status status = giftService.presentGift(dto, currentUserLogin);

        return new ResponseEntity<>(status, HttpStatus.OK);
    }
}
