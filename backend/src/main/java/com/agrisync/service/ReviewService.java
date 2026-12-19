package com.agrisync.service;

import com.agrisync.dto.request.DomainRequests.CreateReviewRequest;
import com.agrisync.dto.response.DomainResponses.ReviewResponse;
import com.agrisync.entity.Booking;
import com.agrisync.entity.Review;
import com.agrisync.entity.User;
import com.agrisync.enums.BookingStatus;
import com.agrisync.exception.BadRequestException;
import com.agrisync.exception.ConflictException;
import com.agrisync.exception.ForbiddenException;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.repository.BookingRepository;
import com.agrisync.repository.ReviewRepository;
import com.agrisync.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final EntityMapper mapper;

    public ReviewService(ReviewRepository reviewRepository,
                         BookingRepository bookingRepository,
                         UserRepository userRepository,
                         EntityMapper mapper) {
        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    @Transactional
    public ReviewResponse create(Long reviewerId, CreateReviewRequest req) {
        Booking booking = bookingRepository.findDetailedById(req.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BadRequestException("Reviews can only be submitted for completed bookings.");
        }
        boolean involved = booking.getResourceOwner().getId().equals(reviewerId)
                || booking.getApprovals().stream().anyMatch(a -> a.getUser().getId().equals(reviewerId));
        if (!involved) {
            throw new ForbiddenException("Only participants of this booking can leave a review.");
        }
        if (reviewRepository.existsByBookingIdAndReviewerId(booking.getId(), reviewerId)) {
            throw new ConflictException("You have already reviewed this booking.");
        }
        User reviewer = userRepository.findDetailedById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewer not found."));
        User reviewee = userRepository.findDetailedById(req.revieweeId())
                .orElseThrow(() -> new ResourceNotFoundException("Reviewee not found."));

        Review review = new Review();
        review.setBooking(booking);
        review.setReviewer(reviewer);
        review.setReviewee(reviewee);
        review.setMachinery(booking.getMachinery());
        review.setVehicle(booking.getVehicle());
        review.setRating(req.rating());
        review.setComment(req.comment());
        return mapper.toReview(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> listReceived(Long userId) {
        return reviewRepository.findByRevieweeIdOrderByCreatedAtDesc(userId).stream()
                .map(mapper::toReview)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> listForMachinery(Long machineryId) {
        return reviewRepository.findByMachineryIdOrderByCreatedAtDesc(machineryId).stream()
                .map(mapper::toReview)
                .toList();
    }
}
