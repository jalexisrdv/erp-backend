package com.jardvcode.erp.checklists.repository.assignment;

import com.jardvcode.erp.checklists.entity.assignment.AssignmentEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AssigmentRepository extends JpaRepository<AssignmentEntity, Long>, JpaSpecificationExecutor {

    Optional<AssignmentEntity> findByFolio(Long folio);

    @Query("SELECT MAX(assignment.folio) FROM AssignmentEntity assignment WHERE assignment.folio BETWEEN :startRange AND :endRange")
    Optional<Long> findMaxFolioInRange(Long startRange, Long endRange);

    @EntityGraph(attributePaths = {"sections", "sections.items", "sections.items.response"})
    Optional<AssignmentEntity> findDetailedById(Long id);

}
