package com.spandev.dating.service.iface;

import com.spandev.dating.entity.Role;

public interface RoleService {

    Role findByRoleName(String roleName);
}
