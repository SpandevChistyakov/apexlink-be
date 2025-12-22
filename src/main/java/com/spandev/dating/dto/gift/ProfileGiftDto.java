package com.spandev.dating.dto.gift;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class ProfileGiftDto implements Serializable {

    private Long fromUser;

    private String userAvatarDir;

    private String userName;

    private Integer userAge;

    private String message;

    private int giftId;

    private boolean privateGift;

    private boolean anonym;

    private boolean msgSeen;

    private boolean anonymToAll;

    private String giftedAt;
}
