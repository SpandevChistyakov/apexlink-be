package com.spandev.dating.service.iface;

import com.spandev.dating.dto.GlobalSoundSettingsDto;
import com.spandev.dating.entity.User;

public interface SoundCacheService {

    GlobalSoundSettingsDto getGlobalSoundSettings(User currentUser);
}
