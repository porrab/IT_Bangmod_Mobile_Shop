package com.example.backend.security;

import com.example.backend.models.AuthUser;
import com.example.backend.exceptions.LoginException;
import com.example.backend.exceptions.UserActiveException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AuthHelpers {

    public static AuthUser getCurrentAuthUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;

        Object principal = auth.getPrincipal();
        return principal instanceof AuthUser ? (AuthUser) principal : null;
    }

    public static AuthUser requireAuthenticatedUser() {
        AuthUser user = getCurrentAuthUser();
        if (user == null) {
            throw new LoginException("User not authenticated");
        }
        return user;
    }

    public static AuthUser requireActiveSeller(Integer sellerId) {
        AuthUser user = requireAuthenticatedUser();
        if (!user.getIsActive()) {
            throw new UserActiveException("User is not active");
        }
        if (!user.getId().equals(sellerId)) {
            throw new LoginException("You cannot access another user's data");
        }
        return user;
    }
}