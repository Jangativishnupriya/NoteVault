
package com.notevault.NoteVault.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import com.notevault.NoteVault.entity.Note;
import com.notevault.NoteVault.service.NoteService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    private static final int PAGE_SIZE = 6;

    // SAFE PAGE NUMBER
    private int safePage(int page) {
        return Math.max(page, 0);
    }

    // ADD PAGINATION DETAILS
    private void addPaginationDetails(
            Page<Note> notePage,
            Model model,
            String keyword,
            String sortBy) {

        model.addAttribute("notes", notePage.getContent());
        model.addAttribute("currentPage", notePage.getNumber());
        model.addAttribute("totalPages", notePage.getTotalPages());
        model.addAttribute("totalItems", notePage.getTotalElements());
        model.addAttribute("hasPrevious", notePage.hasPrevious());
        model.addAttribute("hasNext", notePage.hasNext());
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortBy", sortBy);
    }

    // =====================================
    // ACTIVE NOTES
    // =====================================

    // VIEW ALL NOTES
    @GetMapping("/notes")
    public String viewNotes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "recent") String sortBy,
            Authentication authentication,
            Model model) {

        Page<Note> notePage = noteService.getNotesPage(
                safePage(page),
                PAGE_SIZE,
                sortBy,
                authentication.getName()
        );

        addPaginationDetails(notePage, model, null, sortBy);

        return "notes";
    }

    // SHOW ADD NOTE PAGE
    @GetMapping("/notes/new")
    public String showAddNotePage(Model model) {

        model.addAttribute("note", new Note());

        return "add-note";
    }

    // CREATE NOTE
    @PostMapping("/notes/save")
    public String createNote(
            @Valid @ModelAttribute("note") Note note,
            BindingResult result,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "add-note";
        }

        noteService.createNote(
                note.getTitle(),
                note.getContent(),
                authentication.getName()
        );

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your note has been created successfully!"
        );

        return "redirect:/notes";
    }

    // SHOW EDIT NOTE PAGE
    @GetMapping("/notes/edit/{id}")
    public String showEditNotePage(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        Note note = noteService.getNoteById(
                id,
                authentication.getName()
        );

        model.addAttribute("note", note);

        return "edit-note";
    }

    // UPDATE NOTE
    @PostMapping("/notes/update")
    public String updateNote(
            @Valid @ModelAttribute("note") Note note,
            BindingResult result,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "edit-note";
        }

        noteService.updateNote(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                authentication.getName()
        );

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your note has been updated successfully!"
        );

        return "redirect:/notes";
    }

    // DELETE NOTE - MOVE TO TRASH
    @PostMapping("/notes/delete/{id}")
    public String deleteNote(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        noteService.deleteNote(id, authentication.getName());

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Note moved to Trash successfully!"
        );

        return "redirect:/notes";
    }

    // SEARCH NOTES
    @GetMapping("/notes/search")
    public String searchNotes(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "recent") String sortBy,
            Authentication authentication,
            Model model) {

        if (keyword == null || keyword.isBlank()) {
            return "redirect:/notes";
        }

        Page<Note> notePage = noteService.searchNotesPage(
                keyword.trim(),
                safePage(page),
                PAGE_SIZE,
                sortBy,
                authentication.getName()
        );

        addPaginationDetails(
                notePage,
                model,
                keyword.trim(),
                sortBy
        );

        return "notes";
    }

    // PIN / UNPIN NOTE
    @PostMapping("/notes/pin/{id}")
    public String togglePin(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        noteService.togglePin(id, authentication.getName());

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Note pin status updated successfully!"
        );

        return "redirect:/notes";
    }

    // SORT NOTES
    @GetMapping("/notes/sort")
    public String sortNotes(
            @RequestParam(defaultValue = "recent") String sortBy,
            @RequestParam(defaultValue = "0") int page,
            Authentication authentication,
            Model model) {

        Page<Note> notePage = noteService.getNotesPage(
                safePage(page),
                PAGE_SIZE,
                sortBy,
                authentication.getName()
        );

        addPaginationDetails(notePage, model, null, sortBy);

        return "notes";
    }

    // =====================================
    // ARCHIVED NOTES
    // =====================================

    // ARCHIVE NOTE
    @PostMapping("/notes/archive/{id}")
    public String archiveNote(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        noteService.archiveNote(id, authentication.getName());

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Note archived successfully!"
        );

        return "redirect:/notes";
    }

    // VIEW ARCHIVED NOTES
    @GetMapping("/notes/archived")
    public String showArchivedNotes(
            @RequestParam(defaultValue = "0") int page,
            Authentication authentication,
            Model model) {

        Page<Note> notePage = noteService.getArchivedNotesPage(
                safePage(page),
                PAGE_SIZE,
                authentication.getName()
        );

        if (notePage.getTotalPages() > 0
                && page >= notePage.getTotalPages()) {

            notePage = noteService.getArchivedNotesPage(
                    notePage.getTotalPages() - 1,
                    PAGE_SIZE,
                    authentication.getName()
            );
        }

        model.addAttribute("notes", notePage.getContent());
        model.addAttribute("currentPage", notePage.getNumber());
        model.addAttribute("totalPages", notePage.getTotalPages());
        model.addAttribute("totalItems", notePage.getTotalElements());
        model.addAttribute("hasPrevious", notePage.hasPrevious());
        model.addAttribute("hasNext", notePage.hasNext());

        return "archived-notes";
    }

    // RESTORE ARCHIVED NOTE
    @PostMapping("/notes/restore/{id}")
    public String restoreNote(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        noteService.restoreNote(id, authentication.getName());

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Note restored successfully!"
        );

        return "redirect:/notes/archived";
    }

    // =====================================
    // TRASH
    // =====================================

    // VIEW TRASH
    @GetMapping("/notes/trash")
    public String showTrash(
            @RequestParam(defaultValue = "0") int page,
            Authentication authentication,
            Model model) {

        Page<Note> notePage = noteService.getTrashedNotesPage(
                safePage(page),
                PAGE_SIZE,
                authentication.getName()
        );

        if (notePage.getTotalPages() > 0
                && page >= notePage.getTotalPages()) {

            notePage = noteService.getTrashedNotesPage(
                    notePage.getTotalPages() - 1,
                    PAGE_SIZE,
                    authentication.getName()
            );
        }

        model.addAttribute("notes", notePage.getContent());
        model.addAttribute("currentPage", notePage.getNumber());
        model.addAttribute("totalPages", notePage.getTotalPages());
        model.addAttribute("totalItems", notePage.getTotalElements());
        model.addAttribute("hasPrevious", notePage.hasPrevious());
        model.addAttribute("hasNext", notePage.hasNext());

        return "trash";
    }

    // RESTORE NOTE FROM TRASH
    @PostMapping("/notes/trash/restore/{id}")
    public String restoreFromTrash(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        noteService.restoreFromTrash(
                id,
                authentication.getName()
        );

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Note restored successfully!"
        );

        return "redirect:/notes/trash";
    }

    // PERMANENTLY DELETE NOTE
    @PostMapping("/notes/trash/delete/{id}")
    public String permanentlyDeleteNote(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        noteService.permanentlyDeleteNote(
                id,
                authentication.getName()
        );

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Note permanently deleted!"
        );

        return "redirect:/notes/trash";
    }

    // EMPTY TRASH
    @PostMapping("/notes/trash/empty")
    public String emptyTrash(
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        noteService.emptyTrash(authentication.getName());

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Trash emptied successfully!"
        );

        return "redirect:/notes/trash";
    }
}
