package com.agrisync.repository;

import com.agrisync.entity.CooperativeParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CooperativeParticipantRepository extends JpaRepository<CooperativeParticipant, Long> {
    List<CooperativeParticipant> findByProposalIdOrderBySequenceOrderAsc(Long proposalId);
}
