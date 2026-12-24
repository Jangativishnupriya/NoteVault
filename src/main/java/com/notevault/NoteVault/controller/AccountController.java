package com.notevault.NoteVault.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.notevault.NoteVault.entity.User;
import com.notevault.NoteVault.repository.UserRepository;
import com.notevault.NoteVault.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AccountController {

    private final UserRepository userRepository;
    private final UserService userService;

    // Display account details
    @GetMapping("/account")
    public String accountDetails(
            Authentication authentication,
            Model model) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));

        model.addAttribute("user", user);

        return "account";
    }

    // Display change password page
    @GetMapping("/account/change-password")
    public String showChangePasswordPage() {

        return "change-password";
    }

    // Process password change
    @PostMapping("/account/change-password")
    public String changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            if (currentPassword.isBlank()
                    || newPassword.isBlank()
                    || confirmPassword.isBlank()) {

                throw new IllegalArgumentException(
                    "Please fill in all password fields.");
            }

            if (newPassword.length() < 8) {
                throw new IllegalArgumentException(
                    "New password must contain at least 8 characters.");
            }

            userService.changePassword(
                    authentication.getName(),
                    currentPassword,
                    newPassword,
                    confirmPassword
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your password has been changed successfully!"
            );

            return "redirect:/account";

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );

            return "redirect:/account/change-password";
        }
    }
}
