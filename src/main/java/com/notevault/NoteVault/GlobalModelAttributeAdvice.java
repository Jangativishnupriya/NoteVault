package com.notevault.NoteVault;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.notevault.NoteVault.service.NoteService;

import lombok.RequiredArgsConstructor;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributeAdvice {

    private final NoteService noteService;

    @ModelAttribute("trashCount")
    public long addTrashCount(Authentication authentication) {

        if (authentication == null ||
            !authentication.isAuthenticated() ||
            "anonymousUser".equals(authentication.getPrincipal())) {
            return 0;
        }

        return noteService.getTrashCount(authentication.getName());
    }
}