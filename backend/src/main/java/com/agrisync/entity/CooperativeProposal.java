package com.agrisync.entity;

import com.agrisync.enums.BookingStatus;
import com.agrisync.enums.ProposalType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cooperative_proposals")
public class CooperativeProposal extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "proposal_code", nullable = false, unique = true, length = 40)
    private String proposalCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "proposal_type", nullable = false, length = 30)
    private ProposalType proposalType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machinery_id")
    private Machinery machinery;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "market_id")
    private AgriculturalMarket market;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdBy;

    @Column(name = "scheduled_start_date", nullable = false)
    private LocalDate scheduledStartDate;

    @Column(name = "scheduled_end_date", nullable = false)
    private LocalDate scheduledEndDate;

    @Column(name = "total_acreage", precision = 10, scale = 2)
    private BigDecimal totalAcreage;

    @Column(name = "total_working_hours", precision = 10, scale = 2)
    private BigDecimal totalWorkingHours;

    @Column(name = "total_cargo_weight_kg", precision = 10, scale = 2)
    private BigDecimal totalCargoWeightKg;

    @Column(name = "vehicle_capacity_kg", precision = 10, scale = 2)
    private BigDecimal vehicleCapacityKg;

    @Column(name = "remaining_capacity_kg", precision = 10, scale = 2)
    private BigDecimal remainingCapacityKg;

    @Column(name = "utilization_percent", precision = 5, scale = 2)
    private BigDecimal utilizationPercent;

    @Column(name = "rental_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal rentalCost = BigDecimal.ZERO;

    @Column(name = "mobilization_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal mobilizationCost = BigDecimal.ZERO;

    @Column(name = "transport_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal transportCost = BigDecimal.ZERO;

    @Column(name = "total_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCost = BigDecimal.ZERO;

    @Column(name = "solo_baseline_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal soloBaselineCost = BigDecimal.ZERO;

    @Column(name = "estimated_savings", nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedSavings = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private BookingStatus status = BookingStatus.PROPOSED;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @OneToMany(mappedBy = "proposal", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequenceOrder ASC")
    private List<CooperativeParticipant> participants = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProposalCode() { return proposalCode; }
    public void setProposalCode(String proposalCode) { this.proposalCode = proposalCode; }
    public ProposalType getProposalType() { return proposalType; }
    public void setProposalType(ProposalType proposalType) { this.proposalType = proposalType; }
    public Machinery getMachinery() { return machinery; }
    public void setMachinery(Machinery machinery) { this.machinery = machinery; }
    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }
    public AgriculturalMarket getMarket() { return market; }
    public void setMarket(AgriculturalMarket market) { this.market = market; }
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
    public LocalDate getScheduledStartDate() { return scheduledStartDate; }
    public void setScheduledStartDate(LocalDate scheduledStartDate) { this.scheduledStartDate = scheduledStartDate; }
    public LocalDate getScheduledEndDate() { return scheduledEndDate; }
    public void setScheduledEndDate(LocalDate scheduledEndDate) { this.scheduledEndDate = scheduledEndDate; }
    public BigDecimal getTotalAcreage() { return totalAcreage; }
    public void setTotalAcreage(BigDecimal totalAcreage) { this.totalAcreage = totalAcreage; }
    public BigDecimal getTotalWorkingHours() { return totalWorkingHours; }
    public void setTotalWorkingHours(BigDecimal totalWorkingHours) { this.totalWorkingHours = totalWorkingHours; }
    public BigDecimal getTotalCargoWeightKg() { return totalCargoWeightKg; }
    public void setTotalCargoWeightKg(BigDecimal totalCargoWeightKg) { this.totalCargoWeightKg = totalCargoWeightKg; }
    public BigDecimal getVehicleCapacityKg() { return vehicleCapacityKg; }
    public void setVehicleCapacityKg(BigDecimal vehicleCapacityKg) { this.vehicleCapacityKg = vehicleCapacityKg; }
    public BigDecimal getRemainingCapacityKg() { return remainingCapacityKg; }
    public void setRemainingCapacityKg(BigDecimal remainingCapacityKg) { this.remainingCapacityKg = remainingCapacityKg; }
    public BigDecimal getUtilizationPercent() { return utilizationPercent; }
    public void setUtilizationPercent(BigDecimal utilizationPercent) { this.utilizationPercent = utilizationPercent; }
    public BigDecimal getRentalCost() { return rentalCost; }
    public void setRentalCost(BigDecimal rentalCost) { this.rentalCost = rentalCost; }
    public BigDecimal getMobilizationCost() { return mobilizationCost; }
    public void setMobilizationCost(BigDecimal mobilizationCost) { this.mobilizationCost = mobilizationCost; }
    public BigDecimal getTransportCost() { return transportCost; }
    public void setTransportCost(BigDecimal transportCost) { this.transportCost = transportCost; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
    public BigDecimal getSoloBaselineCost() { return soloBaselineCost; }
    public void setSoloBaselineCost(BigDecimal soloBaselineCost) { this.soloBaselineCost = soloBaselineCost; }
    public BigDecimal getEstimatedSavings() { return estimatedSavings; }
    public void setEstimatedSavings(BigDecimal estimatedSavings) { this.estimatedSavings = estimatedSavings; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public List<CooperativeParticipant> getParticipants() { return participants; }
    public void setParticipants(List<CooperativeParticipant> participants) { this.participants = participants; }
}
