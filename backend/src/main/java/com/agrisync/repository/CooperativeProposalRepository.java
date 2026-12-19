package com.agrisync.repository;

import com.agrisync.entity.CooperativeProposal;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CooperativeProposalRepository extends JpaRepository<CooperativeProposal, Long> {
    @EntityGraph(attributePaths = {"machinery", "vehicle", "market", "participants", "participants.farmer", "participants.farmer.profile", "participants.farm", "participants.farm.village"})
    Optional<CooperativeProposal> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"machinery", "vehicle", "market", "participants", "participants.farmer", "participants.farmer.profile", "participants.farm", "participants.farm.village"})
    @Query("SELECT DISTINCT p FROM CooperativeProposal p LEFT JOIN p.participants part " +
           "WHERE p.createdBy.id = :userId OR part.farmer.id = :userId ORDER BY p.createdAt DESC")
    List<CooperativeProposal> findForUser(@Param("userId") Long userId);
}
