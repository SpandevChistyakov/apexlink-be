package com.spandev.dating.adminService.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.ChangeFieldStatusDto;
import com.spandev.dating.entity.User;

public interface ComplaintProcessService {

    ServerResponse<Void> changeFieldStatus(User currentUser, ChangeFieldStatusDto changeFieldStatusDto);
}
