package com.spandev.dating.service.util;

import com.spandev.dating.dto.BlackLIstDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.exception.common.ActionNotGrantedException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.BlackListService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PermissionUtil {

    private final UserRepository userRepository;

    private final BlackListService blackListService;

    public void checkPermission(UUID userUuid, User currentUser, String methodName) {

        User user = userRepository.findByUuidId(userUuid).orElseThrow(UserNotFoundException::new);
        BlackLIstDto bl = blackListService.isInBlackList(currentUser, userUuid);
        if (user.getDeletionReason() != null || bl.isHeBlockedMe() || bl.isIBlockedHim()) {

            log.warn("""
                    
                    Access denied.
                    Current user UUID: {},
                    User UUID: {},
                    method: {}
                    """, currentUser.getUuidId(), userUuid, methodName);
            throw new ActionNotGrantedException();
        }
    }
}
