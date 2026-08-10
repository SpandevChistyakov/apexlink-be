package com.spandev.dating.ws.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Getter
@Accessors(chain = true)
public class PersonalQueue {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer complaintsCount;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer subtractComplaintsCount;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer supportCount;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer subtractSupportCount;
}
