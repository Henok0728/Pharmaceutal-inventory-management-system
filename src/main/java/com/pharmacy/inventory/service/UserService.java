package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.UserDAO;
import com.pharmacy.inventory.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {

    private static final Set<String> ALLOWED_ROLES = Set.of("admin", "pharmacist", "cashier", "manager");

    private final UserDAO userDAO;
    private final CurrentUserProvider currentUserProvider;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserDAO userDAO, CurrentUserProvider currentUserProvider) {
        this(userDAO, currentUserProvider, new BCryptPasswordEncoder());
    }

    public UserService(UserDAO userDAO, CurrentUserProvider currentUserProvider, PasswordEncoder passwordEncoder) {
        this.userDAO = userDAO;
        this.currentUserProvider = currentUserProvider;
        this.passwordEncoder = passwordEncoder;
    }

    public User authenticate(String email, String rawPassword) {
        if (email == null || email.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }
        Optional<UserDAO.UserAuthRecord> recordOpt = userDAO.findAuthByEmail(email.trim());
        if (recordOpt.isEmpty()) {
            return null;
        }
        UserDAO.UserAuthRecord record = recordOpt.get();
        if (record.passwordHash() == null || !passwordEncoder.matches(rawPassword, record.passwordHash())) {
            return null;
        }
        return record.user();
    }

    public List<User> getAllUsers() {
        AccessControl.requireRole(currentUserProvider, "admin");
        return userDAO.getAllUsers();
    }

    public boolean createUser(String name, String email, String rawPassword, String role) {
        AccessControl.requireRole(currentUserProvider, "admin");
        if (name == null || name.isBlank() || email == null || email.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Name, email, and password are required.");
        }
        String normalizedRole = role == null ? "" : role.trim().toLowerCase();
        if (!ALLOWED_ROLES.contains(normalizedRole)) {
            throw new IllegalArgumentException("Invalid role: " + role);
        }

        User user = new User(0, name.trim(), email.trim(), normalizedRole);
        String passwordHash = passwordEncoder.encode(rawPassword);
        return userDAO.addUser(user, passwordHash);
    }

    public boolean deleteUser(long userId) {
        AccessControl.requireRole(currentUserProvider, "admin");
        return userDAO.deleteUser(userId);
    }
}
