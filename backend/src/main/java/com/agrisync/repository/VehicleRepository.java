package com.agrisync.repository;

import com.agrisync.entity.Vehicle;
import com.agrisync.enums.VerificationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Vehicle v WHERE v.id = :id")
    Optional<Vehicle> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"owner", "owner.profile", "baseVillage", "baseVillage.mandal", "baseVillage.mandal.district"})
    List<Vehicle> findByOwnerIdAndActiveTrueOrderByCreatedAtDesc(Long ownerId);

    @EntityGraph(attributePaths = {"owner", "owner.profile", "baseVillage", "baseVillage.mandal", "baseVillage.mandal.district"})
    List<Vehicle> findByVerificationStatusAndActiveTrueOrderByCreatedAtDesc(VerificationStatus status);

    @EntityGraph(attributePaths = {"owner", "owner.profile", "baseVillage", "baseVillage.mandal", "baseVillage.mandal.district"})
    Optional<Vehicle> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"owner", "owner.profile", "baseVillage", "baseVillage.mandal", "baseVillage.mandal.district"})
    @Query("SELECT v FROM Vehicle v WHERE v.active = true AND v.verificationStatus = 'VERIFIED' " +
           "AND (:minCapacityKg IS NULL OR v.payloadCapacityKg >= :minCapacityKg) " +
           "ORDER BY v.payloadCapacityKg ASC")
    List<Vehicle> searchVerified(@Param("minCapacityKg") BigDecimal minCapacityKg);

    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);

    long countByOwnerIdAndActiveTrue(Long ownerId);
    long countByOwnerIdAndActiveTrueAndVerificationStatus(Long ownerId, VerificationStatus status);
    long countByVerificationStatusAndActiveTrue(VerificationStatus status);
}
