package com.agrisync.repository;

import com.agrisync.entity.BookingStatusHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingStatusHistoryRepository extends JpaRepository<BookingStatusHistory, Long> {
    @EntityGraph(attributePaths = {"changedBy", "changedBy.profile"})
    List<BookingStatusHistory> findByBookingIdOrderByCreatedAtAsc(Long bookingId);
}
