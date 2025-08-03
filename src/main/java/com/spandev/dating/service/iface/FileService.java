package com.spandev.dating.service.iface;

import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

    HttpStatus uploadFile(MultipartFile multipartFile);
}
