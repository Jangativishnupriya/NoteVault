
package com.notevault.NoteVault.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.notevault.NoteVault.dto.RegistrationRequest;
import com.notevault.NoteVault.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    // =====================================
    // DISPLAY LOGIN PAGE
    // =====================================

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    // =====================================
    // DISPLAY REGISTRATION PAGE
    // =====================================

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {

        model.addAttribute(
                "registrationRequest",
                new RegistrationRequest()
        );

        return "register";
    }

    // =====================================
    // PROCESS REGISTRATION
    // =====================================

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("registrationRequest")
            RegistrationRequest request,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "register";
        }

        try {

            userService.registerUser(request);

            return "redirect:/login?registered";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            return "register";
        }
    }
}
