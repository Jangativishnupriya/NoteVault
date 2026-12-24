
package com.notevault.NoteVault.service;

import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.notevault.NoteVault.entity.Note;
import com.notevault.NoteVault.entity.User;
import com.notevault.NoteVault.repository.NoteRepository;
import com.notevault.NoteVault.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    
    private static final Logger logger =
            LoggerFactory.getLogger(NoteService.class);

    // GET LOGGED-IN USER
    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new EntityNotFoundException("User not found"));
    }

    // GET NOTE BELONGING TO USER
    private Note getNoteByIdForUser(Long noteId, String email) {

        User user = getUserByEmail(email);

        return noteRepository.findByIdAndUser_Id(noteId, user.getId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Note not found"));
    }

    // GET NOTE THAT IS NOT IN TRASH
    @Transactional(readOnly = true)
    public Note getNoteById(Long noteId, String email) {

        Note note = getNoteByIdForUser(noteId, email);

        if (note.isDeleted()) {
            throw new EntityNotFoundException("Note not found");
        }

        return note;
    }

    // CREATE NOTE
    public Note createNote(String title, String content, String email) {

        User user = getUserByEmail(email);

        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);
        note.setUser(user);
        
        logger.info("New note created successfully");

        return noteRepository.save(note);
        
    }

    // GET ALL ACTIVE NOTES
    @Transactional(readOnly = true)
    public List<Note> getAllNotes(String email) {

        User user = getUserByEmail(email);

        return noteRepository
                .findAllByUser_IdAndArchivedFalseAndDeletedFalseOrderByPinnedDescUpdatedAtDesc(
                        user.getId());
    }

    // UPDATE NOTE
    public Note updateNote(
            Long noteId, String title, String content, String email) {

        Note note = getNoteById(noteId, email);

        note.setTitle(title);
        note.setContent(content);
        
        logger.info("Note updated successfully. ID: {}", noteId);
        return noteRepository.save(note);
    }

    // SOFT DELETE NOTE - MOVE TO TRASH
    public void deleteNote(Long noteId, String email) {

        Note note = getNoteById(noteId, email);

        note.setDeleted(true);

        noteRepository.save(note);
        
        logger.info("Note moved to trash. ID: {}", noteId);
    }

    // SEARCH ACTIVE NOTES
    @Transactional(readOnly = true)
    public List<Note> searchNotes(String keyword, String email) {

        User user = getUserByEmail(email);

        return noteRepository.searchActiveNotes(
                user.getId(), keyword);
    }

    // PIN / UNPIN NOTE
    public void togglePin(Long noteId, String email) {

        Note note = getNoteById(noteId, email);

        note.setPinned(!note.isPinned());

        noteRepository.save(note);
    }

    // SORT NOTES
    @Transactional(readOnly = true)
    public List<Note> getSortedNotes(String sortBy, String email) {

        List<Note> notes = getAllNotes(email);

        Comparator<Note> comparator;

        switch (sortBy) {

            case "oldest":
                comparator = Comparator.comparing(Note::getCreatedAt);
                break;

            case "titleAsc":
                comparator = Comparator.comparing(
                        Note::getTitle,
                        String.CASE_INSENSITIVE_ORDER);
                break;

            case "titleDesc":
                comparator = Comparator.comparing(
                        Note::getTitle,
                        String.CASE_INSENSITIVE_ORDER).reversed();
                break;

            default:
                comparator = Comparator.comparing(
                        Note::getUpdatedAt,
                        Comparator.reverseOrder());
                break;
        }

        notes.sort(
                Comparator.comparing(Note::isPinned)
                        .reversed()
                        .thenComparing(comparator));

        return notes;
    }

    // ARCHIVE NOTE
    public void archiveNote(Long noteId, String email) {

        Note note = getNoteById(noteId, email);

        note.setArchived(true);

        noteRepository.save(note);
        
        logger.info("Note archived. ID: {}", noteId);
    }

    // GET ARCHIVED NOTES
    @Transactional(readOnly = true)
    public List<Note> getArchivedNotes(String email) {

        User user = getUserByEmail(email);

        return noteRepository
                .findAllByUser_IdAndArchivedTrueAndDeletedFalseOrderByUpdatedAtDesc(
                        user.getId());
    }

    // RESTORE ARCHIVED NOTE
    public void restoreNote(Long noteId, String email) {

        Note note = getNoteById(noteId, email);

        note.setArchived(false);

        noteRepository.save(note);
        
        logger.info("Archived note restored. ID: {}", noteId);
    }

    // ACTIVE NOTES COUNT
    @Transactional(readOnly = true)
    public long getActiveNoteCount(String email) {

        User user = getUserByEmail(email);

        return noteRepository.countByUser_IdAndArchivedFalseAndDeletedFalse(
                user.getId());
    }

    // PINNED NOTES COUNT
    @Transactional(readOnly = true)
    public long getPinnedNoteCount(String email) {

        User user = getUserByEmail(email);

        return noteRepository
                .countByUser_IdAndPinnedTrueAndArchivedFalseAndDeletedFalse(
                        user.getId());
    }

    // ARCHIVED NOTES COUNT
    @Transactional(readOnly = true)
    public long getArchivedNoteCount(String email) {

        User user = getUserByEmail(email);

        return noteRepository.countByUser_IdAndArchivedTrueAndDeletedFalse(
                user.getId());
    }

    // GET SORTING RULES
    private Sort getNoteSort(String sortBy) {

        Sort pinnedFirst = Sort.by(Sort.Order.desc("pinned"));

        switch (sortBy) {

            case "oldest":
                return pinnedFirst.and(
                        Sort.by(Sort.Order.asc("createdAt")));

            case "titleAsc":
                return pinnedFirst.and(
                        Sort.by(Sort.Order.asc("title").ignoreCase()));

            case "titleDesc":
                return pinnedFirst.and(
                        Sort.by(Sort.Order.desc("title").ignoreCase()));

            default:
                return pinnedFirst.and(
                        Sort.by(Sort.Order.desc("updatedAt")));
        }
    }

    // PAGINATED ACTIVE NOTES
    @Transactional(readOnly = true)
    public Page<Note> getNotesPage(
            int page, int size, String sortBy, String email) {

        User user = getUserByEmail(email);

        Pageable pageable = PageRequest.of(
                Math.max(page, 0), size, getNoteSort(sortBy));

        return noteRepository
                .findAllByUser_IdAndArchivedFalseAndDeletedFalse(
                        user.getId(), pageable);
    }

    // PAGINATED SEARCH
    @Transactional(readOnly = true)
    public Page<Note> searchNotesPage(
            String keyword, int page, int size,
            String sortBy, String email) {

        User user = getUserByEmail(email);

        Pageable pageable = PageRequest.of(
                Math.max(page, 0), size, getNoteSort(sortBy));

        return noteRepository.searchActiveNotesPage(
                user.getId(), keyword, pageable);
    }

    // PAGINATED ARCHIVED NOTES
    @Transactional(readOnly = true)
    public Page<Note> getArchivedNotesPage(
            int page, int size, String email) {

        User user = getUserByEmail(email);

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                size,
                Sort.by(Sort.Order.desc("updatedAt")));

        return noteRepository
                .findAllByUser_IdAndArchivedTrueAndDeletedFalse(
                        user.getId(), pageable);
    }

    // ==============================
    // TRASH FUNCTIONALITY
    // ==============================

    // GET TRASHED NOTES
    @Transactional(readOnly = true)
    public List<Note> getTrashedNotes(String email) {

        User user = getUserByEmail(email);

        return noteRepository
                .findAllByUser_IdAndDeletedTrueOrderByUpdatedAtDesc(
                        user.getId());
    }

    // GET TRASH COUNT
    @Transactional(readOnly = true)
    public long getTrashCount(String email) {

        User user = getUserByEmail(email);

        return noteRepository.countByUser_IdAndDeletedTrue(
                user.getId());
    }

    // PAGINATED TRASH NOTES
    @Transactional(readOnly = true)
    public Page<Note> getTrashedNotesPage(
            int page, int size, String email) {

        User user = getUserByEmail(email);

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                size,
                Sort.by(Sort.Order.desc("updatedAt")));

        return noteRepository.findAllByUser_IdAndDeletedTrue(
                user.getId(), pageable);
    }

    // RESTORE NOTE FROM TRASH
    public void restoreFromTrash(Long noteId, String email) {

        Note note = getNoteByIdForUser(noteId, email);

        if (!note.isDeleted()) {
            throw new EntityNotFoundException("Trashed note not found");
        }

        note.setDeleted(false);

        noteRepository.save(note);
        
        logger.info("Note restored from trash. ID: {}", noteId);
    }

    // PERMANENTLY DELETE ONE NOTE
    public void permanentlyDeleteNote(Long noteId, String email) {

        Note note = getNoteByIdForUser(noteId, email);

        if (!note.isDeleted()) {
            throw new IllegalStateException(
                    "Only trashed notes can be permanently deleted");
        }

        noteRepository.delete(note);
        
    	logger.info("Note permanently deleted. ID: {}", noteId);
    }

    // EMPTY TRASH
    public void emptyTrash(String email) {

        User user = getUserByEmail(email);

        List<Note> trashedNotes =
                noteRepository
                        .findAllByUser_IdAndDeletedTrueOrderByUpdatedAtDesc(
                                user.getId());

        noteRepository.deleteAll(trashedNotes);
        
        logger.info("Trash emptied successfully");
    }
}
