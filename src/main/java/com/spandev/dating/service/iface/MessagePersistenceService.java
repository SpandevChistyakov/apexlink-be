package com.spandev.dating.service.iface;

import com.spandev.dating.dto.messages.MessageDto;
import com.spandev.dating.entity.Message;
import com.spandev.dating.entity.User;

public interface MessagePersistenceService {

    Message saveMessageAndOutbox(MessageDto msgDto, User initiator, User recipient);
}
