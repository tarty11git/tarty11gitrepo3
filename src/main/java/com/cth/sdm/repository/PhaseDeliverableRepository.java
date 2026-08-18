package com.cth.sdm.repository;

import com.cth.sdm.model.PhaseDeliverable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PhaseDeliverableRepository extends JpaRepository<PhaseDeliverable, Long> {
    List<PhaseDeliverable> findByPhaseNumberOrderByDeliverableCodeAsc(Integer phaseNumber);
    Optional<PhaseDeliverable> findByDeliverableCode(String deliverableCode);
}
