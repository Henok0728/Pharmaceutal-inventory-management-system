package com.pharmacy.inventory.service;

import com.pharmacy.inventory.model.User;

import java.util.Arrays;
import java.util.Locale;

public final class AccessControl {

    private AccessControl() {
    }

    public static User requireAuthenticated(CurrentUserProvider userProvider) {
        User user = userProvider != null ? userProvider.getCurrentUser() : null;
        if (user == null || user.getRole() == null) {
            throw new AuthorizationException("Authentication required.");
        }
        return user;
    }

    public static User requireRole(CurrentUserProvider userProvider, String... allowedRoles) {
        User user = requireAuthenticated(userProvider);
        String role = user.getRole().trim().toLowerCase(Locale.ROOT);
        boolean allowed = Arrays.stream(allowedRoles)
                .anyMatch(r -> r.equalsIgnoreCase(role));
        if (!allowed) {
            throw new AuthorizationException(
                    "Access denied for role '" + role + "'. Required: " + Arrays.toString(allowedRoles));
        }
        return user;
    }
}
