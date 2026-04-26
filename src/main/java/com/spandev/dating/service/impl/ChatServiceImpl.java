package com.spandev.dating.service.impl;

import com.spandev.dating.dto.messages.ChatPreview;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.messages.InitiatorType;
import com.spandev.dating.repository.MessageRepository;
import com.spandev.dating.service.iface.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final MessageRepository messageRepository;

    @Override
    public List<ChatPreview> getChatPreviewList(User currentUser) {

//        List<Object[]> msgList = messageRepository.findChatPreviewsRaw(currentUser.getId());
        return List.of();
    }

    private List<ChatPreview> mapChats(List<Object[]> msgList) {

//        List<ChatPreview> previews = new ArrayList<>();
//        for (Object[] arr : msgList) {
//
//            UUID chatId = arr[3].equals(InitiatorType.SYSTEM.name()) ? null : UUID.fromString((String) arr[1]);
//            ChatPreview preview = new ChatPreview()
//                    .setChatId(chatId)
//                    .setUnreadCnt((Integer) arr[2])
//                    .setLastMessage(
//                            new ChatPreview.LastMessage()
//                                    .setContent((String) arr[4])
//                                    .setType(arr[])
//                    )
////                    .setRecipient(
////                            new ChatPreview.Recipient()
////                                    .set
////                    )
//        }
        return null;
    }
}
