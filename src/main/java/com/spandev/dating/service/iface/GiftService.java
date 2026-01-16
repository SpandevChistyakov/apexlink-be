package com.spandev.dating.service.iface;

import com.spandev.dating.dto.gift.PresentGiftDto;
import com.spandev.dating.entity.Gift;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.util.Status;

import java.util.List;

public interface GiftService {

    List<Gift> getUserGifts(Long userId);

    Status presentGift(PresentGiftDto dtoString, User currentUser);
}
