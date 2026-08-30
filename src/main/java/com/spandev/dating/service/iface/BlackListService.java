package com.spandev.dating.service.iface;

import com.spandev.dating.dto.BlackLIstDto;
import com.spandev.dating.entity.User;

import java.util.UUID;

public interface BlackListService {

    void addToBlackList(User currentUser, UUID punished);

    boolean removeFromBlackList(User currentUser, UUID forgiven);

    BlackLIstDto isInBlackList(User currentUser, UUID userUuid);
}
