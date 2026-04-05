package com.spandev.dating.service.iface;

import com.spandev.dating.dto.VideoAnswerDto;

import java.util.List;
import java.util.UUID;

public interface UserVideoService {

    List<VideoAnswerDto> getUserVideo(UUID userUuid);
}
