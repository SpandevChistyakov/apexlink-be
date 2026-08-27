package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ChatMuteDto;
import com.spandev.dating.dto.ChatMuteRequest;
import com.spandev.dating.entity.User;

import java.util.List;

public interface MuteService {

    void muteChat(ChatMuteRequest muteRequest, User currentUser);

    void unmuteChat(ChatMuteRequest muteRequest, User currentUser);

    List<ChatMuteDto> getMutedChats(User currentUser);
}
