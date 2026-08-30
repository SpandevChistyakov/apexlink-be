package com.spandev.dating.service.impl;

import com.spandev.dating.dto.BlackLIstDto;
import com.spandev.dating.dto.messages.*;
import com.spandev.dating.entity.Message;
import com.spandev.dating.entity.OutboxMessage;
import com.spandev.dating.entity.User;
import com.spandev.dating.events.ChatMessagesReadEvent;
import com.spandev.dating.events.DeleteMessageEvent;
import com.spandev.dating.events.EditMessageEvent;
import com.spandev.dating.exception.common.EntityNotFoundException;
import com.spandev.dating.exception.message.EditingWindowClosedException;
import com.spandev.dating.exception.message.MessageTooLongException;
import com.spandev.dating.exception.message.OtherUserMessageDeleteException;
import com.spandev.dating.exception.message.SelfMessageException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.mapper.MessageMapper;
import com.spandev.dating.repository.MessageRepository;
import com.spandev.dating.repository.OutboxMessageRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.BlackListService;
import com.spandev.dating.service.iface.UserMessageService;
import com.spandev.dating.service.util.CacheUtil;
import com.spandev.dating.service.util.MapperUtil;
import com.spandev.dating.service.util.MessageUtilService;
import com.spandev.dating.service.util.RedisHealthCheck;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static com.spandev.dating.constant.Constants.CHAT_PAGE_SIZE;
import static com.spandev.dating.constant.Constants.MSG_MAX_LENGTH;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserMessageServiceImpl implements UserMessageService {

    private final MessageRepository messageRepository;

    private final OutboxMessageRepository outboxMessageRepository;

    private final UserRepository userRepository;

    private final MapperUtil mapperUtil;

    private final MessageMapper messageMapper;

    private final CacheUtil cacheUtil;

    private final MessageUtilService messageUtilService;

    private final BlackListService blackListService;

    private final ApplicationEventPublisher eventPublisher;

    private final RedisHealthCheck redisHealthCheck;

    private final static String RECIPIENT = "recipient";

    private final static String INITIATOR = "initiator";

    /**
     * Обрабатывает входящее сообщение от пользователя и сохраняет его в базу данных.
     * <p>
     * В рамках одной транзакции выполняются следующие операции:
     * <ul>
     *   <li>Проверка возможности отправки сообщения</li>
     *   <li>Сохранение сообщения в таблицу {@code messages}</li>
     *   <li>Сохранение события в таблицу {@code outbox_messages} для асинхронной обработки</li>
     * </ul>
     * <p>
     * Запись в outbox будет прочитана через Change Data Capture и доставлена
     * получателю через WebSocket.
     *
     * @param msgDto      данные сообщения
     * @param currentUser текущий аутентифицированный пользователь (отправитель)
     * @throws SelfMessageException    если пользователь пытается написать самому себе
     * @throws MessageTooLongException если длина сообщения превышает допустимую
     * @throws UserNotFoundException   если получатель не найден
     */
    @Override
    @Transactional
    public boolean processMessage(MessageDto msgDto, User currentUser) {

        Map<String, User> users = getUsers(msgDto, currentUser);
        if (chatNotAllowed(users)) {

            return false;
        }

        checkIfMsgPostAllowed(msgDto, currentUser);
        Message msg = saveMsg(msgDto, users);
        saveOutboxMsg(msg);

        return true;
    }

    @Override
    @Transactional
    public boolean processEditMessage(MessageDto msgDto, User currentUser) {

        Map<String, User> users = getUsers(msgDto, currentUser);
        if (chatNotAllowed(users)) {

            return false;
        }

        checkIfMsgPostAllowed(msgDto, currentUser);
        Message msg = editMsg(msgDto, currentUser);
        eventPublisher.publishEvent(
                new EditMessageEvent()
                        .setRecipientUuid(msgDto.getChatId())
                        .setChatId(currentUser.getUuidId())
                        .setClientMessageId(msgDto.getClientMessageId())
                        .setContent(msg.getContent())
                        .setType("editMessage")
        );

        return true;
    }

    private boolean chatNotAllowed(Map<String, User> users) {

        // если получатель заблокирован/удалился или заблокировал текущего
        BlackLIstDto blDto = blackListService.isInBlackList(users.get(INITIATOR), users.get(RECIPIENT).getUuidId());
        return users.get(RECIPIENT).getDeletionReason() != null || blDto.isHeBlockedMe();
    }

    /**
     * Отметить сообщения чата как прочитанные.
     * <p>
     * При вызове этого метода:
     * <ul>
     *   <li>Все непрочитанные сообщения в чате между текущим пользователем и пользователем с UUID = {@code chatId} помечаются как прочитанные ({@code checked = true})</li>
     *   <li>После успешного обновления отправляется WebSocket-уведомление отправителю (пользователю с UUID = {@code chatId}) о том, что сообщения были прочитаны</li>
     * </ul>
     *
     * <p>
     * <b>Важно:</b> данный метод вызывается автоматически если ЭТОТ чат открыт у текущего пользователя на фронтенде в момент отправки сообщения отправителем.
     * Если у текущего пользователя открыт чат, то новое сообщение сразу становится прочитанным,
     * а отправитель получает уведомление об изменении статуса сообщения на {@code checked}.
     *
     * @param chatId      UUID пользователя-собеседника (отправителя сообщений)
     * @param currentUser текущий авторизованный пользователь (получатель сообщений)
     */
    @Override
    @Transactional
    public void setMessagesRead(UUID chatId, User currentUser) {

        messageRepository.setAllReadByInitiatorAndRecipient(chatId, currentUser.getUuidId());
        eventPublisher.publishEvent(
                new ChatMessagesReadEvent()
                        .setChatId(currentUser.getUuidId())
                        .setRecipient(chatId)
        );
    }

    /**
     * Получить сообщения чата с пагинацией.
     * <p>
     * Метод возвращает список сообщений между текущим пользователем и указанным собеседником.
     * Поддерживается курсорная пагинация на основе времени создания сообщения ({@code createdAt}).
     * </p>
     *
     * <p>
     * <b>Алгоритм работы:</b>
     * <ol>
     *   <li>Проверка, что пользователь не пытается получить сообщения из чата с самим собой</li>
     *   <li>Определение направления загрузки:
     *     <ul>
     *       <li>Если {@code cursor == null} — первая загрузка (последние N сообщений)</li>
     *       <li>Если {@code cursor != null} — подгрузка старых сообщений (до указанного курсора)</li>
     *     </ul>
     *   </li>
     *   <li>Запрос в БД с размером страницы CHAT_PAGE_SIZE + 1 (добавляем 1 для определения наличия следующих страниц)</li>
     *   <li>Формирование ответа:
     *     <ul>
     *       <li>Если получено больше CHAT_PAGE_SIZE сообщений — устанавливается {@code nextCursor} и {@code hasMore = true}</li>
     *       <li>Иначе — {@code hasMore = false}, курсор отсутствует</li>
     *     </ul>
     *   </li>
     *   <li>Маппинг сущностей {@link Message} в {@link ChatMessageDto}</li>
     *   <li>Подсчёт непрочитанных сообщений в этом чате</li>
     *   <li>Отметка всех сообщений как прочитанных (где текущий пользователь — получатель)</li>
     *   <li>Публикация события {@link ChatMessagesReadEvent} для WebSocket-уведомления отправителю</li>
     * </ol>
     * </p>
     *
     * <p>
     * <b>Важно:</b> после загрузки сообщений все они автоматически помечаются как прочитанные,
     * а отправитель получает уведомление через WebSocket.
     * </p>
     *
     * @param params      параметры запроса:
     *                    <ul>
     *                      <li>{@code chatId} — UUID собеседника (обязательный)</li>
     *                      <li>{@code cursor} — время последнего загруженного сообщения (опционально, {@code null} для первой загрузки)</li>
     *                    </ul>
     * @param currentUser текущий авторизованный пользователь
     * @return {@link ChatMessagesResponse} — объект, содержащий:
     * <ul>
     *   <li>{@code messages} — список сообщений (не более CHAT_PAGE_SIZE шт.)</li>
     *   <li>{@code nextCursor} — курсор для следующей загрузки ({@code null}, если сообщений больше нет)</li>
     *   <li>{@code hasMore} — {@code true}, если есть ещё сообщения для подгрузки</li>
     *   <li>{@code unreadMessagesCnt} — количество непрочитанных сообщений в этом чате (до их отметки).
     *   Это нужно на фронте, чтобы из общего количества непрочитанных вычесть количество непрочитанных этого чата</li>
     * </ul>
     * @throws IllegalArgumentException если {@code chatId} равен {@code currentUser.getUuidId()} (попытка получить чат с самим собой)
     * @see ChatRequestParams
     * @see ChatMessagesResponse
     * @see ChatMessageDto
     * @see MessageRepository#findFirstPage(UUID, UUID, Pageable)
     * @see MessageRepository#findNextPage(UUID, UUID, Instant, Pageable)
     * @see MessageRepository#findChatMsgCnt(UUID, UUID)
     * @see MessageRepository#setAllReadByInitiatorAndRecipient(UUID, UUID)
     */
    @Override
    @Transactional
    public ChatMessagesResponse getChatMessages(ChatRequestParams params, User currentUser) {

        UUID chatId = params.getChatId();
        baseCheck(chatId, currentUser);
        ChatMessagesResponse response = new ChatMessagesResponse();
        Instant cursor = params.getCursor();

        List<Message> messages;
        Pageable pageable = PageRequest.of(0, CHAT_PAGE_SIZE + 1);

        UUID uuid1 = params.getChatId();
        UUID uuid2 = currentUser.getUuidId();

        if (cursor == null) {
            messages = messageRepository.findFirstPage(uuid1, uuid2, pageable);
        } else {
            messages = messageRepository.findNextPage(uuid1, uuid2, cursor, pageable);
        }

        if (messages.size() > CHAT_PAGE_SIZE) {
            Instant nextCursor = messages.get(CHAT_PAGE_SIZE - 1).getCreatedAt();
            messages = messages.subList(0, CHAT_PAGE_SIZE);
            response
                    .setNextCursor(nextCursor)
                    .setHasMore(true);
        } else {
            response
                    .setNextCursor(null)
                    .setHasMore(false);
        }

        User chatMate = userRepository.findByUuidId(params.getChatId()).orElseThrow(UserNotFoundException::new);
        BlackLIstDto blackLIstDto = blackListService.isInBlackList(currentUser, params.getChatId());
        List<ChatMessageDto> dtos = messages.stream().map(messageMapper::toDto).toList();
        enrichMessagesWithReactions(dtos);
        enrichMessagesWithAnsweredMessages(dtos);
        response
                .setIBlockedHim(blackLIstDto.isIBlockedHim())
                .setChatAllowed(!blackLIstDto.isHeBlockedMe() && chatMate.getDeletionReason() == null)
                .setMessages(dtos);
        log.debug("Messages mapped, response arranged. {}", response);

        int unreadCntInChat = messageRepository.findChatMsgCnt(currentUser.getUuidId(), params.getChatId());
        response.setUnreadMessagesCnt(unreadCntInChat);

        // помечаем все как прочитанные, где текущий пользователь является получателем
        messageRepository.setAllReadByInitiatorAndRecipient(uuid1, uuid2);
        eventPublisher.publishEvent(
                new ChatMessagesReadEvent()
                        .setChatId(currentUser.getUuidId())
                        .setRecipient(chatId)
        );

        return response;
    }

    private void enrichMessagesWithReactions(List<ChatMessageDto> dtos) {

        for (ChatMessageDto dto : dtos) {

            if (dto.isDeleted()) continue;
            List<EmojiDto> emojis;

            if (redisHealthCheck.isRedisAvailable()) {

                emojis = cacheUtil.buildReactionMap(dto.getClientMessageId());
            } else {

                emojis = cacheUtil.fetchEmojiFromDB(dto.getClientMessageId());
            }
            dto
                    .setReactions(
                            new ReactionDto()
                                    .setClientMessageId(dto.getClientMessageId())
                                    .setEmojis(emojis)
                    );
        }
    }

    private void enrichMessagesWithAnsweredMessages(List<ChatMessageDto> dtos) {

        for (ChatMessageDto dto : dtos) {

            if (dto.isDeleted()) continue;
            if (dto.getAnsweredMessage() == null) continue;

            AnsweredMessageDto answeredMessage = messageUtilService.getAnsweredMessageData(dto.getAnswerToClientMessageId());
            dto
                    .setAnsweredMessage(answeredMessage);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public int getUnreadTotal(User currentUser) {

        log.debug("About to fetch total unread messages count of user {}", currentUser.getUuidId());
        int unreadCnt = messageRepository.countUncheckedByUserUuid(currentUser.getUuidId());
        log.debug("{} unread messages found for user {}", unreadCnt, currentUser.getUuidId());

        return unreadCnt;
    }

    @Override
    @Transactional
    public void deleteMessage(UUID clientMessageId, User currentUser) {

        Message message = messageRepository.findByClientMessageIdWithUsers(clientMessageId).orElseThrow(EntityNotFoundException::new);

        UUID initiatorUuid = message.getInitiator().getUuidId();
        UUID recipientUuid = message.getRecipient().getUuidId();
        UUID currentUserUuid = currentUser.getUuidId();
        if (!Objects.equals(initiatorUuid, currentUserUuid)) {

            log.warn("""
                    
                    Attempt to delete other user message.
                    Current user UUID: {},
                    Initiator UUID: {}
                    """, currentUserUuid, initiatorUuid);
            throw new OtherUserMessageDeleteException();
        }

        message.setDeletedAt(Instant.now());
        eventPublisher.publishEvent(
                new DeleteMessageEvent()
                        .setChatId(initiatorUuid)
                        .setRecipientUuid(recipientUuid)
                        .setClientMessageId(clientMessageId)
                        .setType("deleteMessage")
        );
    }

    private void baseCheck(UUID chatId, User currentUser) {

        if (Objects.equals(chatId, currentUser.getUuidId())) {

            throw new IllegalArgumentException("Cannot get messages from chat with yourself. User UUID: " + chatId);
        }
    }

    private void checkIfMsgPostAllowed(MessageDto msgDto, User currentUser) {

        if (msgDto.getChatId().equals(currentUser.getUuidId())) {
            log.warn("User {} attempted to send message to self", currentUser.getUuidId());
            throw new SelfMessageException();
        }

        if (msgDto.getContent().length() > MSG_MAX_LENGTH) {
            log.warn("Message too long: {} chars (max: {})", msgDto.getContent().length(), MSG_MAX_LENGTH);
            throw new MessageTooLongException();
        }
    }

    private Message saveMsg(MessageDto msgDto, Map<String, User> users) {

        Instant createdAt = Instant.now();
        Message answeredMsg = getAnsweredMsg(msgDto.getAnsweredMsg());

        Message msg = new Message()
                .setRecipient(users.get(RECIPIENT))
                .setInitiator(users.get(INITIATOR))
                .setClientMessageId(msgDto.getClientMessageId())
                .setContent(msgDto.getContent())
                .setAnswerTo(answeredMsg)
                .setCreatedAt(createdAt)
                .setChecked(false);

        return messageRepository.save(msg);
    }

    private Message editMsg(MessageDto msgDto, User currentUser) {

        Message message = messageRepository.findByClientMessageId(msgDto.getClientMessageId()).orElseThrow(EntityNotFoundException::new);
        Instant editedAt = Instant.now();
        Instant hourAgo = editedAt.minus(1, ChronoUnit.HOURS);
        if (message.getCreatedAt().isBefore(hourAgo)) {

            log.warn("""
                    
                    Editing window closed
                    Created at: {},
                    Now: {},
                    User UUID: {}
                    Message clientId: {}
                    """, message.getCreatedAt(), editedAt, currentUser.getUuidId(), message.getClientMessageId());
            throw new EditingWindowClosedException();
        }

        message
                .setContent(msgDto.getContent())
                .setEditedAt(editedAt);

        return message;
    }

    private Map<String, User> getUsers(MessageDto msgDto, User currentUser) {

        Map<String, User> res = new HashMap<>();

        List<UUID> userUuids = List.of(msgDto.getChatId(), currentUser.getUuidId());
        List<User> users = userRepository.findAllByUuidIdIn(userUuids);

        User recipient = users
                .stream()
                .filter(u -> u.getUuidId().equals(msgDto.getChatId()))
                .findFirst()
                .orElseThrow(() -> {
                    log.error("Recipient not found: {}", msgDto.getChatId());
                    return new UserNotFoundException();
                });
        User initiator = users
                .stream()
                .filter(u -> u.getUuidId().equals(currentUser.getUuidId()))
                .findFirst()
                .orElseThrow(() -> {
                    log.error("Initiator not found: {}", currentUser.getUuidId());
                    return new UserNotFoundException();
                });

        res.put(RECIPIENT, recipient);
        res.put(INITIATOR, initiator);

        return res;
    }

    private Message getAnsweredMsg(UUID answeredMsgClientMsgId) {

        if (answeredMsgClientMsgId == null) return null;
        Optional<Message> msg = messageRepository.findByClientMessageId(answeredMsgClientMsgId);

        return msg.orElse(null);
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
