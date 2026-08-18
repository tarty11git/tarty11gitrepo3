package com.cth.sdm.repository;

import com.cth.sdm.model.AuditTrail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditTrailRepository extends JpaRepository<AuditTrail, Long> {
    List<AuditTrail> findByDocIdOrderByTimestampDesc(String docId);
    List<AuditTrail> findAllByOrderByTimestampDesc();
}
