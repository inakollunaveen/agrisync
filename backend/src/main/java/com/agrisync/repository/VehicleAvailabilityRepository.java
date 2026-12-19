package com.agrisync.repository;

import com.agrisync.entity.VehicleAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface VehicleAvailabilityRepository extends JpaRepository<VehicleAvailability, Long> {
    List<VehicleAvailability> findByVehicleIdOrderByAvailableFromAsc(Long vehicleId);

    @Query("SELECT COUNT(a) > 0 FROM VehicleAvailability a WHERE a.vehicle.id = :vehicleId " +
           "AND a.booked = false AND a.availableFrom <= :startDate AND a.availableTo >= :endDate")
    boolean isAvailableForRange(@Param("vehicleId") Long vehicleId,
                                @Param("startDate") LocalDate startDate,
                                @Param("endDate") LocalDate endDate);
}
