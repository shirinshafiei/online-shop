package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.example.model.User;
import org.example.service.exception.AuthenticationException;
import org.example.service.exception.DuplicateException;
import org.example.service.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthServiceTest {

    private TestShop shop;

    @BeforeEach
    void setUp() {
        shop = new TestShop();
    }

    @Test
    void registerStoresOnlyAHashOfThePassword() {
        User user = shop.authService.register("Ali", "ali@test.com", "", "mypassword");
        assertNotEquals("mypassword", user.getPasswordHash());
        assertTrue(shop.hasher.matches("mypassword", user.getPasswordHash()));
    }

    @Test
    void registerRejectsDuplicateEmail() {
        assertThrows(DuplicateException.class,
                () -> shop.authService.register("Other", "sara@test.com", "", "mypassword"));
    }

    @Test
    void registerRejectsInvalidEmailAndMissingContact() {
        assertThrows(ValidationException.class,
                () -> shop.authService.register("Ali", "not-an-email", "", "mypassword"));
        assertThrows(ValidationException.class,
                () -> shop.authService.register("Ali", "", "", "mypassword"));
    }

    @Test
    void loginWithWrongPasswordFails() {
        assertThrows(AuthenticationException.class, () -> shop.authService.login("sara@test.com", "wrong-pass"));
    }

    @Test
    void loginWithCorrectPasswordStartsASessionAndLogoutEndsIt() {
        shop.authService.login("sara@test.com", "secret1");
        assertEquals("Sara", shop.session.getCurrentUser().getName());
        shop.authService.logout();
        assertThrows(AuthenticationException.class, () -> shop.cartService.getMyCart());
    }

    @Test
    void passwordCanBeResetWithTheCode() {
        String code = shop.passwordResetService.requestPasswordReset("sara@test.com");
        shop.passwordResetService.resetPassword(code, "newsecret");
        shop.authService.login("sara@test.com", "newsecret");
        assertEquals("Sara", shop.session.getCurrentUser().getName());
    }
}
