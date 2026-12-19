package com.agrisync.repository;

import com.agrisync.entity.Farm;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FarmRepository extends JpaRepository<Farm, Long> {
    @EntityGraph(attributePaths = {"farmer", "farmer.profile", "village", "village.mandal", "village.mandal.district"})
    List<Farm> findByFarmerIdAndActiveTrueOrderByCreatedAtDesc(Long farmerId);

    @EntityGraph(attributePaths = {"farmer", "farmer.profile", "village", "village.mandal", "village.mandal.district"})
    Optional<Farm> findDetailedByIdAndActiveTrue(Long id);

    @EntityGraph(attributePaths = {"farmer", "farmer.profile", "village", "village.mandal", "village.mandal.district"})
    @Query("SELECT f FROM Farm f WHERE f.active = true AND f.sharingAllowed = true AND f.farmer.id <> :farmerId " +
           "AND (:cropType IS NULL OR LOWER(f.cropType) = LOWER(:cropType))")
    List<Farm> findNearbyCandidateFarms(@Param("farmerId") Long farmerId, @Param("cropType") String cropType);

    long countByFarmerIdAndActiveTrue(Long farmerId);
}
