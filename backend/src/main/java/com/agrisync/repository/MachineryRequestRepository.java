package com.agrisync.repository;

import com.agrisync.entity.MachineryRequest;
import com.agrisync.enums.MachineryType;
import com.agrisync.enums.RequestStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MachineryRequestRepository extends JpaRepository<MachineryRequest, Long> {
    @EntityGraph(attributePaths = {"farmer", "farmer.profile", "farm", "farm.village"})
    List<MachineryRequest> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);

    @EntityGraph(attributePaths = {"farmer", "farmer.profile", "farm", "farm.village"})
    Optional<MachineryRequest> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"farmer", "farmer.profile", "farm", "farm.village"})
    @Query("SELECT r FROM MachineryRequest r WHERE r.status = 'OPEN' AND r.sharingAllowed = true " +
           "AND r.machineryType = :type AND LOWER(r.cropType) = LOWER(:cropType) " +
           "AND r.preferredStartDate <= :endDate AND r.preferredEndDate >= :startDate " +
           "ORDER BY r.deadlineDate ASC")
    List<MachineryRequest> findOpenMatchingRequests(@Param("type") MachineryType type,
                                                      @Param("cropType") String cropType,
                                                      @Param("startDate") LocalDate startDate,
                                                      @Param("endDate") LocalDate endDate);

    long countByFarmerIdAndStatus(Long farmerId, RequestStatus status);
}
