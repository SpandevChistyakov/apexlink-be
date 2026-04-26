package com.spandev.dating.service.impl;

import com.spandev.dating.dto.messages.MessageDto;
import com.spandev.dating.entity.Message;
import com.spandev.dating.entity.OutboxMessage;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.messages.InitiatorType;
import com.spandev.dating.enums.messages.MessageType;
import com.spandev.dating.exception.message.MessageTooLongException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.MessageRepository;
import com.spandev.dating.repository.OutboxMessageRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.SystemMessageService;
import com.spandev.dating.service.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.MSG_MAX_LENGTH;

@Slf4j
@Service
@RequiredArgsConstructor
public class SystemMessageServiceImpl implements SystemMessageService {

    private final MessageRepository messageRepository;

    private final OutboxMessageRepository outboxMessageRepository;

    private final UserRepository userRepository;

    private final MapperUtil mapperUtil;

    /**
     * Обрабатывает входящее сообщение от системы и сохраняет его в базу данных.
     * <p>
     * В рамках одной транзакции выполняются следующие операции:
     * <ul>
     *   <li>Проверка длины сообщения</li>
     *   <li>Сохранение сообщения в таблицу {@code messages}</li>
     *   <li>Если это greetingMsg, то здесь возвращаем управление, потому как отправлять
     *   сообщение через webSocket не надо - пользователь еще не авторизован и сообщение
     *   будет гарантированно отправлено в пустоту</li>
     *   <li>Сохранение события в таблицу {@code outbox_messages} для асинхронной обработки</li>
     * </ul>
     * <p>
     * Запись в outbox будет прочитана через Change Data Capture и доставлена
     * получателю через WebSocket.
     *
     * @param msgDto данные сообщения
     * @param greetingMsg приветственное сообщение при регистрации
     * @throws MessageTooLongException если длина сообщения превышает допустимую
     * @throws UserNotFoundException   если получатель не найден
     */
    @Override
    @Transactional
    public void processMessage(MessageDto msgDto, boolean greetingMsg) {

        validateMsgLength(msgDto);
        Message msg = saveMsg(msgDto);
        if (greetingMsg) return;
        saveOutboxMsg(msg);
    }

    private void validateMsgLength(MessageDto msgDto) {

        if (msgDto.getContent().length() > MSG_MAX_LENGTH) {
            log.warn("Message too long: {} chars (max: {})", msgDto.getContent().length(), MSG_MAX_LENGTH);
            throw new MessageTooLongException();
        }
    }

    private Message saveMsg(MessageDto msgDto) {

        User recipient = getRecipient(msgDto.getChatId());

        Message msg = new Message()
                .setRecipient(recipient)
                .setInitiator(null)
                .setClientMessageId(msgDto.getClientMessageId())
                .setInitiatorType(InitiatorType.SYSTEM)
                .setContent(msgDto.getContent())
                .setMessageType(MessageType.valueOf(msgDto.getMessageType()))
                .setAnswerTo(null)
                .setCreatedAt(Instant.now())
                .setChecked(false);

        return messageRepository.save(msg);
    }

    private User getRecipient(UUID recipientUuid) {

        return userRepository.findByUuidId(recipientUuid).orElseThrow(UserNotFoundException::new);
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
        payload.put("recipient_id", msg.getRecipient().getUuidId().toString());
        payload.put("initiator_id", null);
        payload.put("initiator_type", msg.getInitiatorType().name());
        payload.put("content", msg.getContent());
        payload.put("message_type", msg.getMessageType().name());
        payload.put("answer_to", null);
        payload.put("checked", false);
        payload.put("created_at", Instant.now().toString());

        return payload;
    }
}
