package com.spandev.dating.dto.gift;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class PresentGiftDto {

    private Long toUser;

    private Long fromUser;

    private int giftId;

    private String message;

    private boolean privateGift;

    private boolean anonym;

    private boolean msgSeen;

    private boolean anonymToAll;
}
