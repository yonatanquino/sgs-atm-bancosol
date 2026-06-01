package com.example.sgsatm.util;

import com.example.sgsatm.entity.User;
import jakarta.servlet.http.HttpSession;

public final class SessionUser {
    public static final String USER = "SESSION_USER";
    public static final String SESSION_LOG_ID = "SESSION_LOG_ID";
    public static final String RECEIPT = "LAST_RECEIPT";

    private SessionUser() {}

    public static User get(HttpSession session) {
        return (User) session.getAttribute(USER);
    }
}
