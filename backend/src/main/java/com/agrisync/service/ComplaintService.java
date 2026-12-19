package com.agrisync.service;

import com.agrisync.dto.request.DomainRequests.CreateComplaintRequest;
import com.agrisync.dto.request.DomainRequests.ResolveComplaintRequest;
import com.agrisync.dto.response.DomainResponses.ComplaintResponse;
import com.agrisync.entity.Booking;
import com.agrisync.entity.Complaint;
import com.agrisync.entity.User;
import com.agrisync.enums.ComplaintStatus;
import com.agrisync.enums.NotificationType;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.notification.NotificationService;
import com.agrisync.repository.BookingRepository;
import com.agrisync.repository.ComplaintRepository;
import com.agrisync.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ComplaintService {
    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final NotificationService notificationService;
    private final EntityMapper mapper;

    public ComplaintService(ComplaintRepository complaintRepository,
                            UserRepository userRepository,
                            BookingRepository bookingRepository,
                            NotificationService notificationService,
                            EntityMapper mapper) {
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.notificationService = notificationService;
        this.mapper = mapper;
    }

    @Transactional
    public ComplaintResponse create(Long userId, CreateComplaintRequest req) {
        User raisedBy = userRepository.findDetailedById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Complaint c = new Complaint();
        c.setRaisedBy(raisedBy);
        if (req.againstUserId() != null) {
            User against = userRepository.findDetailedById(req.againstUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Target user not found."));
            c.setAgainstUser(against);
        }
        if (req.bookingId() != null) {
            Booking booking = bookingRepository.findDetailedById(req.bookingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Referenced booking not found."));
            c.setBooking(booking);
        }
        c.setSubject(req.subject().trim());
        c.setDescription(req.description().trim());
        c.setPriority(req.priority());
        c.setStatus(ComplaintStatus.OPEN);
        Complaint saved = complaintRepository.save(c);
        return mapper.toComplaint(complaintRepository.findDetailedById(saved.getId()).orElse(saved));
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> listMine(Long userId) {
        return complaintRepository.findByRaisedByIdOrderByCreatedAtDesc(userId).stream()
                .map(mapper::toComplaint)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> listAll() {
        return complaintRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(mapper::toComplaint)
                .toList();
    }

    @Transactional
    public ComplaintResponse resolve(Long complaintId, Long adminUserId, ResolveComplaintRequest req) {
        Complaint c = complaintRepository.findDetailedById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
        User admin = userRepository.findDetailedById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Administrator not found."));
        c.setStatus(req.status());
        c.setAdminResolutionNotes(req.resolutionNotes().trim());
        c.setResolvedBy(admin);
        c.setResolvedAt(Instant.now());
        Complaint saved = complaintRepository.save(c);

        notificationService.send(
                saved.getRaisedBy(),
                "Complaint Updated: " + saved.getSubject(),
                "Status: " + saved.getStatus() + ". Note: " + saved.getAdminResolutionNotes(),
                NotificationType.COMPLAINT_UPDATED,
                "COMPLAINT",
                saved.getId()
        );
        return mapper.toComplaint(saved);
    }
}
