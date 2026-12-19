package com.agrisync.repository;

import com.agrisync.entity.Review;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByBookingIdAndReviewerId(Long bookingId, Long reviewerId);

    @EntityGraph(attributePaths = {"booking", "reviewer", "reviewer.profile"})
    List<Review> findByRevieweeIdOrderByCreatedAtDesc(Long revieweeId);

    @EntityGraph(attributePaths = {"booking", "reviewer", "reviewer.profile"})
    List<Review> findByMachineryIdOrderByCreatedAtDesc(Long machineryId);

    @Query("SELECT COALESCE(AVG(r.rating), 0) FROM Review r WHERE r.reviewee.id = :revieweeId")
    Double averageRatingForUser(@Param("revieweeId") Long revieweeId);
}
