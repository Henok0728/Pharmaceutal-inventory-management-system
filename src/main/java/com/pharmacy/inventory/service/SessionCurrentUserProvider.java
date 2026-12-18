package com.pharmacy.inventory.service;

import com.pharmacy.inventory.model.User;
import com.pharmacy.inventory.util.UserSession;
import org.springframework.stereotype.Component;

@Component
public class SessionCurrentUserProvider implements CurrentUserProvider {
    @Override
    public User getCurrentUser() {
        return UserSession.getCurrentUser();
    }
}
