
package com.notevault.NoteVault.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.notevault.NoteVault.entity.Note;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    // ACTIVE NOTES
    List<Note> findAllByUser_IdAndArchivedFalseAndDeletedFalseOrderByPinnedDescUpdatedAtDesc(
            Long userId);

    // FIND NOTE BELONGING TO USER
    Optional<Note> findByIdAndUser_Id(Long id, Long userId);

    // ARCHIVED NOTES
    List<Note> findAllByUser_IdAndArchivedTrueAndDeletedFalseOrderByUpdatedAtDesc(
            Long userId);

    // TRASHED NOTES
    List<Note> findAllByUser_IdAndDeletedTrueOrderByUpdatedAtDesc(
            Long userId);

    // NOTE COUNTS
    long countByUser_IdAndArchivedFalseAndDeletedFalse(Long userId);

    long countByUser_IdAndPinnedTrueAndArchivedFalseAndDeletedFalse(Long userId);

    long countByUser_IdAndArchivedTrueAndDeletedFalse(Long userId);

    long countByUser_IdAndDeletedTrue(Long userId);

    // PAGINATION: ACTIVE NOTES
    Page<Note> findAllByUser_IdAndArchivedFalseAndDeletedFalse(
            Long userId,
            Pageable pageable
    );

    // PAGINATION: ARCHIVED NOTES
    Page<Note> findAllByUser_IdAndArchivedTrueAndDeletedFalse(
            Long userId,
            Pageable pageable
    );

    // PAGINATION: TRASHED NOTES
    Page<Note> findAllByUser_IdAndDeletedTrue(
            Long userId,
            Pageable pageable
    );

    // SEARCH ACTIVE NOTES
    @Query("""
        SELECT n FROM Note n
        WHERE n.user.id = :userId
        AND n.archived = false
        AND n.deleted = false
        AND (
            LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        ORDER BY n.pinned DESC, n.updatedAt DESC
        """)
    List<Note> searchActiveNotes(
            @Param("userId") Long userId,
            @Param("keyword") String keyword
    );

    // PAGINATION: SEARCH ACTIVE NOTES
    @Query(
        value = """
            SELECT n FROM Note n
            WHERE n.user.id = :userId
            AND n.archived = false
            AND n.deleted = false
            AND (
                LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            """,
        countQuery = """
            SELECT COUNT(n) FROM Note n
            WHERE n.user.id = :userId
            AND n.archived = false
            AND n.deleted = false
            AND (
                LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            """
    )
    Page<Note> searchActiveNotesPage(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
