package com.aimp.domain.repository;

import com.aimp.domain.model.Playbook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for Playbook entity
 */
@Repository
public interface PlaybookRepository extends JpaRepository<Playbook, Long> {

    Optional<Playbook> findByNameAndVersion(String name, String version);

    List<Playbook> findByStatus(Playbook.PlaybookStatus status);

    List<Playbook> findByPlaybookType(Playbook.PlaybookType playbookType);

    List<Playbook> findByCategory(String category);

    List<Playbook> findByAiGenerated(boolean aiGenerated);

    @Query("SELECT p FROM Playbook p WHERE p.status = 'PUBLISHED' AND p.playbookType = :type")
    List<Playbook> findPublishedByType(@Param("type") Playbook.PlaybookType type);

    @Query("SELECT p FROM Playbook p WHERE p.aiGenerated = true")
    List<Playbook> findAiGeneratedPlaybooks();

    @Query("SELECT p FROM Playbook p WHERE p.category = :category AND p.status = 'PUBLISHED'")
    List<Playbook> findPublishedByCategory(@Param("category") String category);

    @Query("SELECT p FROM Playbook p WHERE p.tags LIKE %:tag%")
    List<Playbook> findByTagsContaining(@Param("tag") String tag);
}
