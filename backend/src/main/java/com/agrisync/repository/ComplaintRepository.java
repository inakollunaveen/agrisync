package com.agrisync.repository;

import com.agrisync.entity.Complaint;
import com.agrisync.enums.ComplaintStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    @EntityGraph(attributePaths = {"raisedBy", "raisedBy.profile", "againstUser", "againstUser.profile", "booking", "resolvedBy", "resolvedBy.profile"})
    List<Complaint> findByRaisedByIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"raisedBy", "raisedBy.profile", "againstUser", "againstUser.profile", "booking", "resolvedBy", "resolvedBy.profile"})
    List<Complaint> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"raisedBy", "raisedBy.profile", "againstUser", "againstUser.profile", "booking", "resolvedBy", "resolvedBy.profile"})
    Optional<Complaint> findDetailedById(Long id);

    long countByStatusIn(Collection<ComplaintStatus> statuses);
}
