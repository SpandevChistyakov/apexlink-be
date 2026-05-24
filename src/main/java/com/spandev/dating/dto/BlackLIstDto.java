package com.spandev.dating.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class BlackLIstDto {

    @JsonProperty("iBlockedHim")
    private boolean iBlockedHim;    // я заблокировал его

    @JsonProperty("heBlockedMe")
    private boolean heBlockedMe;    // он заблокировал меня
}
