package com.spandev.dating.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.spandev.dating.enums.ReadinessStatuses;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StatusDto {

    private Integer id;

    private String name;

    private String emoji;

    private Boolean offline;

    private String category;

    private String displayName;

    public static StatusDto fromEnum(ReadinessStatuses status) {

        if (status == null) return null;

        StatusDto dto = new StatusDto();
        dto.setId(status.getId());
        dto.setName(status.getName());
        dto.setEmoji(status.getEmoji());
        dto.setOffline(status.isOfflineContext());
        dto.setCategory(status.getActivityContext());
        dto.setDisplayName(status.getDisplayName());
        return dto;
    }
}
