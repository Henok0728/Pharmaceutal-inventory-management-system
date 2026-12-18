package com.pharmacy.inventory.service;

import com.pharmacy.inventory.dao.UserDAO;
import com.pharmacy.inventory.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class UserServiceTest {

    @Test
    void createUser_hashesPasswordWithBcrypt_andAuthenticateVerifiesWithoutStoringHashOnSessionUser() {
        UserDAO userDAO = mock(UserDAO.class);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User admin = new User(1L, "Admin", "admin@pharmacy.com", "admin");
        UserService userService = new UserService(userDAO, () -> admin, encoder);

        AtomicReference<String> capturedHash = new AtomicReference<>();
        when(userDAO.addUser(any(User.class), anyString())).thenAnswer(invocation -> {
            capturedHash.set(invocation.getArgument(1));
            return true;
        });

        boolean created = userService.createUser("New Pharmacist", "pharm@pharmacy.com", "StrongPass!9", "pharmacist");
        assertTrue(created);
        assertNotNull(capturedHash.get());
        assertNotEquals("StrongPass!9", capturedHash.get());
        assertTrue(capturedHash.get().startsWith("$2a$") || capturedHash.get().startsWith("$2b$"));
        assertTrue(encoder.matches("StrongPass!9", capturedHash.get()));

        User storedUser = new User(5L, "New Pharmacist", "pharm@pharmacy.com", "pharmacist");
        when(userDAO.findAuthByEmail("pharm@pharmacy.com"))
                .thenReturn(Optional.of(new UserDAO.UserAuthRecord(storedUser, capturedHash.get())));

        User authenticated = userService.authenticate("pharm@pharmacy.com", "StrongPass!9");
        assertNotNull(authenticated);
        assertEquals("pharmacist", authenticated.getRole());

        // Session User model must not hold any password or password_hash field
        for (Field f : User.class.getDeclaredFields()) {
            assertFalse(f.getName().toLowerCase().contains("password"),
                    "User model should not expose password fields: " + f.getName());
        }

        assertNull(userService.authenticate("pharm@pharmacy.com", "wrong-password"));
    }

    @Test
    void userManagementOperations_requireAdminRole() {
        UserDAO userDAO = mock(UserDAO.class);
        User manager = new User(2L, "Manager", "manager@pharmacy.com", "manager");
        UserService userService = new UserService(userDAO, () -> manager);

        assertThrows(AuthorizationException.class, userService::getAllUsers);
        assertThrows(AuthorizationException.class, () ->
                userService.createUser("X", "x@pharmacy.com", "pw", "cashier"));
        assertThrows(AuthorizationException.class, () -> userService.deleteUser(99L));
        verifyNoInteractions(userDAO);
    }
}
