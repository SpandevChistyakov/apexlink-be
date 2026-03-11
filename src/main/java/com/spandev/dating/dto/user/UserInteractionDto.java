package com.spandev.dating.dto.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class UserInteractionDto {

    private UUID uuidId;

    private String name;

    private Integer gender;

    private int picsCnt;

    private int age;

    private boolean premium;

    private Instant viewedAt;

    private UserInteractionUrlsDto urls;

    private String mainCity;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<String> secondaryCities;

    private String onlineStatus;

}