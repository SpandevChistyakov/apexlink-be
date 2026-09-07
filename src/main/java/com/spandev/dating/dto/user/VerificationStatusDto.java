package com.spandev.dating.dto.user;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class VerificationStatusDto {

    private boolean verified;

    private String verificationPhotoStatus;
}
