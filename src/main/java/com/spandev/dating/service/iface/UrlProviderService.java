package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.model.UserPhotoUrl;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

public interface UrlProviderService {

    ResponseEntity<ServerResponse<UserPhotoUrl>> getUserPhotoUrls(UUID userUuid, User currentUser, String breakPoint);

    ResponseEntity<ServerResponse<String>> getHeaderAvatarUrl(User currentUser);

    String getThumbnailLink(UUID userUuid);

    String getThumbnailLinkCD(UUID userUuid);

}
