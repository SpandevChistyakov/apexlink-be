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

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private UUID uuidId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String name;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer gender;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer picsCnt;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer age;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Boolean premium;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Instant actionTime;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private UserInteractionUrlsDto urls;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String mainCity;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<String> secondaryCities;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String onlineStatus;

}