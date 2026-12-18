package com.pharmacy.inventory.service;

import com.pharmacy.inventory.model.User;

@FunctionalInterface
public interface CurrentUserProvider {
    User getCurrentUser();
}
