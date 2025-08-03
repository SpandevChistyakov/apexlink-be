package com.spandev.dating.securityservice.iface;

import com.spandev.dating.entity.User;

public interface SecurityUtilService {

    String createRefreshToken(User user);

    String createAccessToken(String login);

    User fetchUser(String login);
}
