package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.photo.ConfirmUploadRequest;
import com.spandev.dating.dto.photo.PhotoStatusResponse;
import com.spandev.dating.dto.photo.PresignedUploadRequest;
import com.spandev.dating.dto.photo.PresignedUploadResponse;
import com.spandev.dating.entity.User;

public interface PhotoUploadService {

    ServerResponse<PresignedUploadResponse> createPresignedUpload(PresignedUploadRequest req, User currentUser);

    ServerResponse<Void> confirmUpload(ConfirmUploadRequest req, User currentUser);

    ServerResponse<PhotoStatusResponse> getPhotoStatus(Long photoId, User currentUser);
}