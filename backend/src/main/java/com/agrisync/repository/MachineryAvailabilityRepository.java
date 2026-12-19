package com.agrisync.repository;

import com.agrisync.entity.MachineryAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MachineryAvailabilityRepository extends JpaRepository<MachineryAvailability, Long> {
    List<MachineryAvailability> findByMachineryIdOrderByAvailableFromAsc(Long machineryId);

    @Query("SELECT COUNT(a) > 0 FROM MachineryAvailability a WHERE a.machinery.id = :machineryId " +
           "AND a.booked = false AND a.availableFrom <= :startDate AND a.availableTo >= :endDate")
    boolean isAvailableForRange(@Param("machineryId") Long machineryId,
                                @Param("startDate") LocalDate startDate,
                                @Param("endDate") LocalDate endDate);
}
