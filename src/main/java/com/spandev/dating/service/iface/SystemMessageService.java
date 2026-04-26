package com.spandev.dating.service.iface;

import com.spandev.dating.dto.messages.MessageDto;

public interface SystemMessageService {

    void processMessage(MessageDto msgDto, boolean greeting);
}
