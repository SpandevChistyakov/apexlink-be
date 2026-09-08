package com.spandev.dating.service.iface;

import com.spandev.dating.dto.user.VerificationStatusDto;
import com.spandev.dating.entity.User;

public interface VerificationStatusService {

    VerificationStatusDto getVerificationStatus(User currentUser);
}
