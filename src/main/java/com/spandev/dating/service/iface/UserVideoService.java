package com.spandev.dating.service.iface;

import com.spandev.dating.dto.VideoAnswerDto;
import com.spandev.dating.entity.User;

import java.util.List;
import java.util.UUID;

public interface UserVideoService {

    List<VideoAnswerDto> getUserVideo(User currentUser, UUID userUuid);
}
