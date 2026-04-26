package com.spandev.dating.service.iface;

import com.spandev.dating.dto.messages.ChatPreview;
import com.spandev.dating.entity.User;

import java.util.List;

public interface ChatService {

    List<ChatPreview> getChatPreviewList(User currentUser);
}
