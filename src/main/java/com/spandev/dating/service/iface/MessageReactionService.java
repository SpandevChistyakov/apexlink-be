package com.spandev.dating.service.iface;

import com.spandev.dating.dto.messages.PostReactionDto;
import com.spandev.dating.entity.User;

import java.util.UUID;

public interface MessageReactionService {

    void sendReaction(PostReactionDto reactionDto, User currentUser);

    void deleteReaction(UUID clientMessageId, UUID chatId, Long emojiId, User currentUser);
}
