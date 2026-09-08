package com.spandev.dating.dto.user;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class VerificationStatusDto {

    private UUID recipientUuid;

    private boolean verified;

    private String verificationPhotoStatus;

    private int totalPhotosCnt;

    private int verifiedPhotosCnt;

    private int pendingPhotosCnt;

    private int blockedPhotosCnt;
}
