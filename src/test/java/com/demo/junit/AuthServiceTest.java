package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    private final DataStore dataStore = DataStore.getInstance();
    private AuthService service;

    @BeforeEach
    void resetData() {
        dataStore.reset();
        service = new AuthService(dataStore);
    }

    @Test
    @DisplayName("TC_JU_01 - login trims and ignores username case")
    void tcJu01LoginNormalizesUsername() {
        User user = service.login(" ADMIN ", "Admin123");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("TC_JU_02 - locked user is rejected")
    void tcJu02LockedUser() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> service.login("locked", "Locked123"));
        assertEquals("Tài khoản đã bị khóa", error.getMessage());
    }

    @Test
    @DisplayName("TC_JU_03 - valid registration creates active USER")
    void tcJu03ValidRegistration() {
        int previousMaxId = dataStore.findAllUsers().stream().mapToInt(User::getId).max().orElse(0);
        int previousCount = dataStore.findAllUsers().size();

        User user = service.register(" abc ", " abc@cinema.local ", "Abc123", "Abc123");

        assertEquals("abc", user.getUsername());
        assertEquals("abc@cinema.local", user.getEmail());
        assertTrue(user.getId() > previousMaxId);
        assertEquals("USER", user.getRole());
        assertTrue(user.isActive());
        assertEquals(previousCount + 1, dataStore.findAllUsers().size());
    }

    @Test
    @DisplayName("TC_JU_04 - username shorter than three characters is rejected")
    void tcJu04ShortUsername() {
        int previousCount = dataStore.findAllUsers().size();
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.register("ab", "ab@cinema.local", "Abc123", "Abc123"));
        assertTrue(error.getMessage().contains("Tên đăng nhập"));
        assertEquals(previousCount, dataStore.findAllUsers().size());
    }

    @Test
    @DisplayName("TC_JU_05 - password shorter than six characters is rejected")
    void tcJu05ShortPassword() {
        int previousCount = dataStore.findAllUsers().size();
        assertFalse(service.isValidPassword("Abc12"));
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.register("user5", "user5@cinema.local", "Abc12", "Abc12"));
        assertTrue(error.getMessage().contains("Mật khẩu"));
        assertEquals(previousCount, dataStore.findAllUsers().size());
    }
}
