package com.spandev.dating.adminService.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.UserRestrictionDto;
import com.spandev.dating.entity.User;

public interface UserRestrictionService {

    ServerResponse<Void> handleRestrictUser(UserRestrictionDto restrictionDto, User currentUser);
}
