package com.cth.sdm.repository;

import com.cth.sdm.model.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {
    Optional<DocumentEntity> findByDocId(String docId);
    List<DocumentEntity> findByPhaseNumber(Integer phaseNumber);
    List<DocumentEntity> findByAppCode(String appCode);
    List<DocumentEntity> findByStatus(String status);
    List<DocumentEntity> findByDeliverableCodeOrderByVersionNumberDesc(String deliverableCode);
}
