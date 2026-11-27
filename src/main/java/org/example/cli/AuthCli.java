package org.example.cli;

import org.example.model.User;
import org.example.service.AuthService;

public class AuthCli {

    private final AuthService authService;
    private final ConsoleIO io;

    public AuthCli(AuthService authService, ConsoleIO io) {
        this.authService = authService;
        this.io = io;
    }

    public void handleRegister() {
        String name = io.readLine("Full name: ");
        String email = io.readLine("Email (Enter to skip): ");
        String phone = io.readLine("Phone number (Enter to skip): ");
        String password = io.readLine("Password: ");
        authService.register(name, email, phone, password);
        io.println("Your account was created. You can log in now.");
    }

    public void handleLogin() {
        String identifier = io.readLine("Email or phone number: ");
        String password = io.readLine("Password: ");
        User user = authService.login(identifier, password);
        io.println("Welcome, " + user.getName() + "!");
    }

    public void handleLogout() {
        authService.logout();
        io.println("You have been logged out.");
    }

    public void handleForgotPassword() {
        String identifier = io.readLine("Your email or phone number: ");
        String code = authService.requestPasswordReset(identifier);
        io.println("(Simulated message) Your reset code is: " + code);
        String enteredCode = io.readLine("Enter the reset code: ");
        String newPassword = io.readLine("New password: ");
        authService.resetPassword(enteredCode, newPassword);
        io.println("Your password was changed. You can log in now.");
    }
}
