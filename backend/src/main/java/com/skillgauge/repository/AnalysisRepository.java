package com.skillgauge.repository;

import com.skillgauge.model.Analysis;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AnalysisRepository extends JpaRepository<Analysis, Long> {

    List<Analysis> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    // Used so a user can only read their own analyses.
    Optional<Analysis> findByIdAndOwnerId(Long id, Long ownerId);
}
