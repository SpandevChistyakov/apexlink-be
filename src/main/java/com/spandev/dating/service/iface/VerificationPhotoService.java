package com.spandev.dating.service.iface;

import com.spandev.dating.entity.User;
import org.springframework.web.multipart.MultipartFile;

public interface VerificationPhotoService {

    void uploadPhoto(MultipartFile photo, User currentUser);
}
