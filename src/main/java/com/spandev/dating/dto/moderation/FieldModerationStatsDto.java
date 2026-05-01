package com.spandev.dating.dto.moderation;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.spandev.dating.enums.moderation.AppealStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Map;

@Getter
@Setter
@Accessors(chain = true)
public class FieldModerationStatsDto {

    @JsonProperty("moderationStatsMap")
    private Map<String, FieldModerationData> moderationStatsMap;

    @Getter
    @Setter
    @Accessors(chain = true)
    public static class FieldModerationData {

        @JsonProperty("finalStatus")
        private FinalModerationStatus finalStatus;

        @JsonProperty("appealStatus")
        private AppealStatus appealStatus;

        @JsonProperty("appealAllowed")
        private boolean appealAllowed;

        @JsonProperty("timeLeft")
        private Long timeLeft;
    }
}