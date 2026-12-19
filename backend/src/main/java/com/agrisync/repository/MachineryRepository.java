package com.agrisync.repository;

import com.agrisync.entity.Machinery;
import com.agrisync.enums.MachineryType;
import com.agrisync.enums.VerificationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MachineryRepository extends JpaRepository<Machinery, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM Machinery m WHERE m.id = :id")
    Optional<Machinery> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"owner", "owner.profile", "village", "village.mandal", "village.mandal.district", "compatibleCrops"})
    List<Machinery> findByOwnerIdAndActiveTrueOrderByCreatedAtDesc(Long ownerId);

    @EntityGraph(attributePaths = {"owner", "owner.profile", "village", "village.mandal", "village.mandal.district", "compatibleCrops"})
    List<Machinery> findByVerificationStatusAndActiveTrueOrderByCreatedAtDesc(VerificationStatus status);

    @EntityGraph(attributePaths = {"owner", "owner.profile", "village", "village.mandal", "village.mandal.district", "compatibleCrops"})
    Optional<Machinery> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"owner", "owner.profile", "village", "village.mandal", "village.mandal.district", "compatibleCrops"})
    @Query("SELECT DISTINCT m FROM Machinery m LEFT JOIN m.compatibleCrops cc " +
           "WHERE m.active = true AND m.verificationStatus = 'VERIFIED' " +
           "AND (:type IS NULL OR m.machineryType = :type) " +
           "AND (:cropType IS NULL OR LOWER(cc.cropType) = LOWER(:cropType))")
    List<Machinery> searchVerified(@Param("type") MachineryType type, @Param("cropType") String cropType);

    long countByOwnerIdAndActiveTrue(Long ownerId);
    long countByOwnerIdAndActiveTrueAndVerificationStatus(Long ownerId, VerificationStatus status);
    long countByVerificationStatusAndActiveTrue(VerificationStatus status);
}
