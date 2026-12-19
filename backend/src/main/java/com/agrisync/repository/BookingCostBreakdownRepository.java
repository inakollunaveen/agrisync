package com.agrisync.repository;

import com.agrisync.entity.BookingCostBreakdown;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingCostBreakdownRepository extends JpaRepository<BookingCostBreakdown, Long> {
    List<BookingCostBreakdown> findByBookingId(Long bookingId);
}
