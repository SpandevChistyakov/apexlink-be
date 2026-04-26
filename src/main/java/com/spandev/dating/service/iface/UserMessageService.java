package com.spandev.dating.service.iface;

import com.spandev.dating.dto.messages.MessageDto;
import com.spandev.dating.entity.User;

public interface UserMessageService {

    void processMessage(MessageDto msgDto, User currentUser);
}
