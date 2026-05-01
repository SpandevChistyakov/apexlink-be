package com.spandev.dating.dto.moderation;

import java.util.List;

public record BatchResponse(List<ModerationResult> results) {

}