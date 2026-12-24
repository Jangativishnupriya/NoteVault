
package com.notevault.NoteVault.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.notevault.NoteVault.service.NoteService;

import lombok.RequiredArgsConstructor;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final NoteService noteService;

    @ModelAttribute
    public void addGlobalAttributes(
            Authentication authentication,
            Model model) {

        if (authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            String email = authentication.getName();

            model.addAttribute("trashCount",
                    noteService.getTrashCount(email));
        }
    }
}
