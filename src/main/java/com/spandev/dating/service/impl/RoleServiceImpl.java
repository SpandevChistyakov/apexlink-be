package com.spandev.dating.service.impl;

import com.spandev.dating.entity.Role;
import com.spandev.dating.repository.RoleRepository;
import com.spandev.dating.service.iface.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository repository;

    @Override
    public Role findByRoleName(String roleName) {

        return repository.findByRoleName(roleName);
    }
}
