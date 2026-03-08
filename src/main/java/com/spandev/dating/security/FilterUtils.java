package com.spandev.dating.security;

import org.springframework.stereotype.Component;

@Component
public class FilterUtils {


    public boolean isServicePath(String path) {
        return path.startsWith("/swagger-ui/")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-resources/")
                || path.startsWith("/webjars/")
                || path.startsWith("/auth/login")
                || path.startsWith("/auth/logout")
                || path.startsWith("/register/new")
                || path.startsWith("/register/emailAvailable/")
                || path.startsWith("/api/secure/restorePasswordQuery")
                || path.startsWith("/api/secure/restorePassword")
                || path.startsWith("/api/secure/confirmRestore")
                || path.startsWith("/api/secure/validateRestorePasswordToken")
                || path.startsWith("/api/secure/changePassword")
                || path.startsWith("/api/users/addTest")
                || path.startsWith("/register/reserve")
                || path.startsWith("/api/email/completeChange")
                || path.startsWith("/ws")
                // ********* тестовые
                // ********* тестовые

                // ******************
                // ******************
//                || path.startsWith("/users/gallery")
                || path.startsWith("/api/users/search")
                || path.startsWith("/api/cache/")
                || path.startsWith("/static/models")
                || path.startsWith("/register/deleteReservedUser")
                || path.startsWith("/allocation")
                || path.startsWith("/auth/refresh");
    }
}
