package com.agrisync.controller;

import com.agrisync.dto.request.DomainRequests.ApprovalActionRequest;
import com.agrisync.dto.request.DomainRequests.BookingStatusTransitionRequest;
import com.agrisync.dto.request.DomainRequests.DirectMachineryBookingRequest;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.BookingResponse;
import com.agrisync.dto.response.PagedResponse;
import com.agrisync.enums.BookingStatus;
import com.agrisync.enums.RoleName;
import com.agrisync.security.CurrentUser;
import com.agrisync.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public ApiResponse<PagedResponse<BookingResponse>> list(
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ApiResponse.ok(bookingService.searchBookings(CurrentUser.id(), isAdmin, status, search, page, size, sortBy, sortDir));
    }

    @GetMapping("/{id}")
    public ApiResponse<BookingResponse> getById(@PathVariable Long id) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ApiResponse.ok(bookingService.getDetailed(id, CurrentUser.id(), isAdmin));
    }

    @PostMapping("/direct")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<BookingResponse>> createDirect(@Valid @RequestBody DirectMachineryBookingRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Booking request submitted.",
                        bookingService.createDirectMachineryBooking(req, CurrentUser.id())));
    }

    @PostMapping("/{id}/approve")
    public ApiResponse<BookingResponse> approve(@PathVariable Long id,
                                                @RequestBody(required = false) ApprovalActionRequest req) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        String remarks = req != null ? req.remarks() : null;
        return ApiResponse.ok("Approval recorded.",
                bookingService.respondApproval(id, CurrentUser.id(), true, remarks, isAdmin));
    }

    @PostMapping("/{id}/reject")
    public ApiResponse<BookingResponse> reject(@PathVariable Long id,
                                               @RequestBody(required = false) ApprovalActionRequest req) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        String remarks = req != null ? req.remarks() : null;
        return ApiResponse.ok("Rejection recorded.",
                bookingService.respondApproval(id, CurrentUser.id(), false, remarks, isAdmin));
    }

    @PostMapping("/{id}/status")
    public ApiResponse<BookingResponse> transition(@PathVariable Long id,
                                                   @Valid @RequestBody BookingStatusTransitionRequest req) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ApiResponse.ok("Booking status updated.",
                bookingService.transitionStatus(id, req.status(), req.reason(), CurrentUser.id(), isAdmin));
    }
}
