package com.spandev.dating.service.util;

import com.spandev.dating.dto.messages.AnsweredMessageDto;
import com.spandev.dating.entity.Message;
import com.spandev.dating.exception.common.EntityNotFoundException;
import com.spandev.dating.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageUtilService {

    private final MessageRepository messageRepository;

    @Transactional(readOnly = true)
    public AnsweredMessageDto getAnsweredMessageData(UUID clientMessageId) {

        if (clientMessageId == null) return null;

        Message answeredMessage = messageRepository.findByClientMessageIdWithAuthor(clientMessageId)
                .orElseThrow(EntityNotFoundException::new);

        return new AnsweredMessageDto()
                .setClientMessageId(answeredMessage.getClientMessageId())
                .setContent(answeredMessage.getDeletedAt() == null ? answeredMessage.getContent() : null)
                .setAuthorName(answeredMessage.getInitiator().getName())
                .setDeleted(answeredMessage.getDeletedAt() != null);
    }
}
