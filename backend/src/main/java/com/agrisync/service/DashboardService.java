package com.agrisync.service;

import com.agrisync.dto.response.DomainResponses.*;
import com.agrisync.enums.*;
import com.agrisync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

@Service
public class DashboardService {
    private final FarmRepository farmRepository;
    private final MachineryRequestRepository machineryRequestRepository;
    private final TransportationRequestRepository transportationRequestRepository;
    private final BookingApprovalRepository approvalRepository;
    private final BookingRepository bookingRepository;
    private final NotificationRepository notificationRepository;
    private final MachineryRepository machineryRepository;
    private final VehicleRepository vehicleRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ComplaintRepository complaintRepository;

    public DashboardService(FarmRepository farmRepository,
                            MachineryRequestRepository machineryRequestRepository,
                            TransportationRequestRepository transportationRequestRepository,
                            BookingApprovalRepository approvalRepository,
                            BookingRepository bookingRepository,
                            NotificationRepository notificationRepository,
                            MachineryRepository machineryRepository,
                            VehicleRepository vehicleRepository,
                            ReviewRepository reviewRepository,
                            UserRepository userRepository,
                            ComplaintRepository complaintRepository) {
        this.farmRepository = farmRepository;
        this.machineryRequestRepository = machineryRequestRepository;
        this.transportationRequestRepository = transportationRequestRepository;
        this.approvalRepository = approvalRepository;
        this.bookingRepository = bookingRepository;
        this.notificationRepository = notificationRepository;
        this.machineryRepository = machineryRepository;
        this.vehicleRepository = vehicleRepository;
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.complaintRepository = complaintRepository;
    }

    @Transactional(readOnly = true)
    public FarmerDashboardStats farmerStats(Long farmerId) {
        BigDecimal spend = nonNull(bookingRepository.sumFarmerSpend(farmerId));
        BigDecimal savings = nonNull(bookingRepository.sumFarmerSavings(farmerId));
        return new FarmerDashboardStats(
                farmRepository.countByFarmerIdAndActiveTrue(farmerId),
                machineryRequestRepository.countByFarmerIdAndStatus(farmerId, RequestStatus.OPEN),
                transportationRequestRepository.countByFarmerIdAndStatus(farmerId, RequestStatus.OPEN),
                approvalRepository.countByUserIdAndStatus(farmerId, ApprovalStatus.PENDING),
                spend,
                savings,
                notificationRepository.countByUserIdAndReadFalse(farmerId)
        );
    }

    @Transactional(readOnly = true)
    public OwnerDashboardStats machineryOwnerStats(Long ownerId) {
        Double avg = reviewRepository.averageRatingForUser(ownerId);
        return new OwnerDashboardStats(
                machineryRepository.countByOwnerIdAndActiveTrue(ownerId),
                machineryRepository.countByOwnerIdAndActiveTrueAndVerificationStatus(ownerId, VerificationStatus.VERIFIED),
                machineryRepository.countByOwnerIdAndActiveTrueAndVerificationStatus(ownerId, VerificationStatus.PENDING),
                bookingRepository.countByResourceOwnerIdAndStatus(ownerId, BookingStatus.PROPOSED),
                bookingRepository.countByResourceOwnerIdAndStatus(ownerId, BookingStatus.COMPLETED),
                nonNull(bookingRepository.sumCompletedEarningsForOwner(ownerId)),
                avg != null ? BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP).doubleValue() : 0.0,
                notificationRepository.countByUserIdAndReadFalse(ownerId)
        );
    }

    @Transactional(readOnly = true)
    public OwnerDashboardStats vehicleOwnerStats(Long ownerId) {
        Double avg = reviewRepository.averageRatingForUser(ownerId);
        return new OwnerDashboardStats(
                vehicleRepository.countByOwnerIdAndActiveTrue(ownerId),
                vehicleRepository.countByOwnerIdAndActiveTrueAndVerificationStatus(ownerId, VerificationStatus.VERIFIED),
                vehicleRepository.countByOwnerIdAndActiveTrueAndVerificationStatus(ownerId, VerificationStatus.PENDING),
                bookingRepository.countByResourceOwnerIdAndStatus(ownerId, BookingStatus.PROPOSED),
                bookingRepository.countByResourceOwnerIdAndStatus(ownerId, BookingStatus.COMPLETED),
                nonNull(bookingRepository.sumCompletedEarningsForOwner(ownerId)),
                avg != null ? BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP).doubleValue() : 0.0,
                notificationRepository.countByUserIdAndReadFalse(ownerId)
        );
    }

    @Transactional(readOnly = true)
    public AdminDashboardStats adminStats() {
        return new AdminDashboardStats(
                userRepository.count(),
                userRepository.countByRoleName(RoleName.FARMER),
                userRepository.countByRoleName(RoleName.MACHINERY_OWNER),
                userRepository.countByRoleName(RoleName.VEHICLE_OWNER),
                machineryRepository.countByVerificationStatusAndActiveTrue(VerificationStatus.PENDING),
                vehicleRepository.countByVerificationStatusAndActiveTrue(VerificationStatus.PENDING),
                bookingRepository.countByStatusIn(Set.of(BookingStatus.PROPOSED, BookingStatus.CONFIRMED, BookingStatus.IN_PROGRESS)),
                bookingRepository.countByStatus(BookingStatus.COMPLETED),
                complaintRepository.countByStatusIn(Set.of(ComplaintStatus.OPEN, ComplaintStatus.IN_REVIEW)),
                nonNull(bookingRepository.sumTotalPlatformSavings())
        );
    }

    private BigDecimal nonNull(BigDecimal v) {
        return v != null ? v.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}
