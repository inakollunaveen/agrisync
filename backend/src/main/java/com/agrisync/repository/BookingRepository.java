package com.agrisync.repository;

import com.agrisync.entity.Booking;
import com.agrisync.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = {"machinery", "vehicle", "resourceOwner", "resourceOwner.profile", "proposal", "approvals", "approvals.user", "approvals.user.profile", "costBreakdowns", "costBreakdowns.farmer", "costBreakdowns.farmer.profile", "costBreakdowns.farm"})
    Optional<Booking> findDetailedById(Long id);

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.machinery.id = :machineryId " +
           "AND b.status IN :activeStatuses AND b.startDate <= :endDate AND b.endDate >= :startDate " +
           "AND (:excludeBookingId IS NULL OR b.id <> :excludeBookingId)")
    boolean existsOverlappingMachineryBooking(@Param("machineryId") Long machineryId,
                                              @Param("activeStatuses") Collection<BookingStatus> activeStatuses,
                                              @Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate,
                                              @Param("excludeBookingId") Long excludeBookingId);

    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.vehicle.id = :vehicleId " +
           "AND b.status IN :activeStatuses AND b.startDate <= :endDate AND b.endDate >= :startDate " +
           "AND (:excludeBookingId IS NULL OR b.id <> :excludeBookingId)")
    boolean existsOverlappingVehicleBooking(@Param("vehicleId") Long vehicleId,
                                            @Param("activeStatuses") Collection<BookingStatus> activeStatuses,
                                            @Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate,
                                            @Param("excludeBookingId") Long excludeBookingId);

    @Query("SELECT COUNT(DISTINCT b.id) > 0 FROM Booking b JOIN b.costBreakdowns cb " +
           "WHERE cb.farm.id = :farmId AND b.status IN :activeStatuses")
    boolean existsActiveBookingForFarm(@Param("farmId") Long farmId,
                                       @Param("activeStatuses") Collection<BookingStatus> activeStatuses);

    @EntityGraph(attributePaths = {"machinery", "vehicle", "resourceOwner", "resourceOwner.profile"})
    @Query("SELECT DISTINCT b FROM Booking b LEFT JOIN b.approvals a " +
           "WHERE (:isAdmin = true OR b.resourceOwner.id = :userId OR b.createdBy.id = :userId OR a.user.id = :userId) " +
           "AND (:status IS NULL OR b.status = :status) " +
           "AND (:search IS NULL OR LOWER(b.bookingCode) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Booking> searchBookings(@Param("userId") Long userId,
                                 @Param("isAdmin") boolean isAdmin,
                                 @Param("status") BookingStatus status,
                                 @Param("search") String search,
                                 Pageable pageable);

    List<Booking> findByStatusAndExpiresAtBefore(BookingStatus status, Instant cutoff);

    long countByStatusIn(Collection<BookingStatus> statuses);
    long countByStatus(BookingStatus status);
    long countByResourceOwnerIdAndStatus(Long ownerId, BookingStatus status);

    @Query("SELECT COALESCE(SUM(b.totalCost), 0) FROM Booking b WHERE b.resourceOwner.id = :ownerId AND b.status = 'COMPLETED'")
    BigDecimal sumCompletedEarningsForOwner(@Param("ownerId") Long ownerId);

    @Query("SELECT COALESCE(SUM(b.estimatedSavings), 0) FROM Booking b WHERE b.status IN ('CONFIRMED', 'IN_PROGRESS', 'COMPLETED')")
    BigDecimal sumTotalPlatformSavings();

    @Query("SELECT COALESCE(SUM(cb.amount), 0) FROM BookingCostBreakdown cb WHERE cb.farmer.id = :farmerId AND cb.booking.status IN ('CONFIRMED', 'IN_PROGRESS', 'COMPLETED')")
    BigDecimal sumFarmerSpend(@Param("farmerId") Long farmerId);

    @Query("SELECT COALESCE(SUM(cp.estimatedSavings), 0) FROM CooperativeParticipant cp JOIN Booking b ON b.proposal.id = cp.proposal.id WHERE cp.farmer.id = :farmerId AND b.status IN ('CONFIRMED', 'IN_PROGRESS', 'COMPLETED')")
    BigDecimal sumFarmerSavings(@Param("farmerId") Long farmerId);
}
