package com.agrisync.repository;

import com.agrisync.entity.BookingApproval;
import com.agrisync.enums.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingApprovalRepository extends JpaRepository<BookingApproval, Long> {
    List<BookingApproval> findByBookingId(Long bookingId);
    Optional<BookingApproval> findByBookingIdAndUserId(Long bookingId, Long userId);
    long countByUserIdAndStatus(Long userId, ApprovalStatus status);
}
