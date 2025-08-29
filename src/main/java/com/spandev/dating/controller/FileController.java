package com.spandev.dating.controller;

import com.spandev.dating.entity.Gift;
import com.spandev.dating.service.iface.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public ResponseEntity<Void> uploadPic(@RequestParam("userpic") MultipartFile file) {

        HttpStatus status = fileService.uploadFile(file);

        return new ResponseEntity<>(status);
    }

//    @PostMapping("/gifts/{userId}")
//    public ResponseEntity<List<Gift>> fetchGifts(@PathVariable Long userId) {
//
//        HttpStatus status = fileService.uploadFile(file);
//
//        return new ResponseEntity<>(status);
//    }
}
