package com.cth.sdm.repository;

import com.cth.sdm.model.ApprovalRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalRequestRepository extends JpaRepository<ApprovalRequest, Long> {
    List<ApprovalRequest> findByStatus(String status);
    List<ApprovalRequest> findByDocId(String docId);
    List<ApprovalRequest> findByMakerUsername(String makerUsername);
}
