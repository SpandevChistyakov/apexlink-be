package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.VideoUploadRequest;
import com.spandev.dating.entity.User;
import jakarta.validation.Valid;

public interface VideoFileService {

    ServerResponse<Void> uploadVideo(@Valid VideoUploadRequest request, User currentUser);

    void deleteVideo(User currentUser, String fileName);
}
