package com.agrisync.repository;

import com.agrisync.entity.TransportationRequest;
import com.agrisync.enums.RequestStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransportationRequestRepository extends JpaRepository<TransportationRequest, Long> {
    @EntityGraph(attributePaths = {"farmer", "farmer.profile", "farm", "farm.village", "market", "market.village"})
    List<TransportationRequest> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);

    @EntityGraph(attributePaths = {"farmer", "farmer.profile", "farm", "farm.village", "market", "market.village"})
    List<TransportationRequest> findByStatusOrderByPickupDateAsc(RequestStatus status);

    @EntityGraph(attributePaths = {"farmer", "farmer.profile", "farm", "farm.village", "market", "market.village"})
    Optional<TransportationRequest> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"farmer", "farmer.profile", "farm", "farm.village", "market", "market.village"})
    @Query("SELECT t FROM TransportationRequest t WHERE t.status = 'OPEN' AND t.market.id = :marketId " +
           "AND t.pickupDate = :pickupDate AND t.sharingAllowed = true ORDER BY t.weightKg DESC")
    List<TransportationRequest> findOpenForGrouping(@Param("marketId") Long marketId,
                                                    @Param("pickupDate") LocalDate pickupDate);

    long countByFarmerIdAndStatus(Long farmerId, RequestStatus status);
}
