package com.spandev.dating.events;

import com.spandev.dating.dto.like.LikeRequestDto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LikeProcessedEvent {

    private LikeRequestDto requestDto;
}
