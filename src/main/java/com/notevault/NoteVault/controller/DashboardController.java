
package com.notevault.NoteVault.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.notevault.NoteVault.service.NoteService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final NoteService noteService;

    @GetMapping({"/dashboard", "/user/dashboard"})
    public String showDashboard(Authentication authentication, Model model) {

        String email = authentication.getName();

        model.addAttribute("email", email);

        model.addAttribute("activeNoteCount",
                noteService.getActiveNoteCount(email));

        model.addAttribute("pinnedNoteCount",
                noteService.getPinnedNoteCount(email));

        model.addAttribute("archivedNoteCount",
                noteService.getArchivedNoteCount(email));

        model.addAttribute("trashCount",
                noteService.getTrashCount(email));

        return "dashboard";
    }
}
