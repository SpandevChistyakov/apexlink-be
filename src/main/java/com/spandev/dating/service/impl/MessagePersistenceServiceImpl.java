package com.spandev.dating.service.impl;

import com.spandev.dating.dto.messages.MessageDto;
import com.spandev.dating.entity.Message;
import com.spandev.dating.entity.OutboxMessage;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.MessageRepository;
import com.spandev.dating.repository.OutboxMessageRepository;
import com.spandev.dating.service.iface.MessagePersistenceService;
import com.spandev.dating.service.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessagePersistenceServiceImpl implements MessagePersistenceService {

    private final MessageRepository messageRepository;

    private final OutboxMessageRepository outboxMessageRepository;

    private final MapperUtil mapperUtil;

    /**
     * Сохраняет сообщение и запись в outbox в отдельной транзакции.
     * Идемпотентен: если сообщение с таким clientMessageId уже есть — возвращает его.
     * <p>
     * Используется REQUIRES_NEW, чтобы при DataIntegrityViolationException
     * откатывалась только эта транзакция, а не вся родительская.
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Message saveMessageAndOutbox(MessageDto msgDto,
                                        User initiator,
                                        User recipient) {

        // 1. Идемпотентность: проверяем, не сохранили ли уже
        Optional<Message> existing = messageRepository.findByClientMessageId(msgDto.getClientMessageId());
        if (existing.isPresent()) {
            log.warn("Message with clientMessageId {} already exists — idempotent retry",
                    msgDto.getClientMessageId());
            return existing.get();
        }

        // 2. Создаём и сохраняем сообщение
        Instant createdAt = Instant.now();
        Message answeredMsg = getAnsweredMsg(msgDto.getAnsweredMsg());

        Message msg = new Message()
                .setRecipient(recipient)
                .setInitiator(initiator)
                .setClientMessageId(msgDto.getClientMessageId())
                .setContent(msgDto.getContent())
                .setAnswerTo(answeredMsg)
                .setCreatedAt(createdAt)
                .setChecked(false);

        msg = messageRepository.save(msg);
        log.debug("Message saved: id={}, clientMessageId={}", msg.getId(), msg.getClientMessageId());

        // 3. Сохраняем outbox
        saveOutboxMsg(msg);

        return msg;
    }

    private Message getAnsweredMsg(UUID answeredMsgClientMsgId) {

        if (answeredMsgClientMsgId == null) return null;
        return messageRepository.findByClientMessageId(answeredMsgClientMsgId).orElse(null);
    }

    private void saveOutboxMsg(Message msg) {

        Map<String, Object> payload = getPayloadObj(msg);
        String payloadJson = mapperUtil.objToJsonString(payload);

        OutboxMessage outboxMsg = new OutboxMessage()
                .setAggregateId(msg.getId())
                .setAggregateType("MESSAGE")
                .setEventType("MESSAGE_CREATED")
                .setPayload(payloadJson)
                .setClientMessageId(msg.getClientMessageId());

        outboxMessageRepository.save(outboxMsg);

        log.debug("Outbox message saved for message_id: {}", msg.getId());
    }

    private Map<String, Object> getPayloadObj(Message msg) {

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message_id", msg.getId());
        payload.put("client_message_id", String.valueOf(msg.getClientMessageId()));
        payload.put("recipient_id", msg.getRecipient().getUuidId().toString());
        payload.put("initiator_id", msg.getInitiator().getUuidId().toString());
        payload.put("content", msg.getContent());
        payload.put("answer_to", msg.getAnswerTo() != null ? msg.getAnswerTo().getClientMessageId() : null);
        payload.put("checked", false);
        payload.put("created_at", msg.getCreatedAt().toString());

        return payload;
    }
}