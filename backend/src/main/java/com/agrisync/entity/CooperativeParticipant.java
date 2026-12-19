package com.agrisync.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "cooperative_participants", uniqueConstraints = @UniqueConstraint(columnNames = {"proposal_id", "farm_id"}))
public class CooperativeParticipant extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proposal_id", nullable = false)
    private CooperativeProposal proposal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farmer_id", nullable = false)
    private User farmer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farm_id", nullable = false)
    private Farm farm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "machinery_request_id")
    private MachineryRequest machineryRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transportation_request_id")
    private TransportationRequest transportationRequest;

    @Column(name = "sequence_order", nullable = false)
    private int sequenceOrder;

    @Column(name = "acreage_share", precision = 10, scale = 2)
    private BigDecimal acreageShare;

    @Column(name = "weight_share_kg", precision = 10, scale = 2)
    private BigDecimal weightShareKg;

    @Column(name = "scheduled_hours", precision = 10, scale = 2)
    private BigDecimal scheduledHours;

    @Column(name = "scheduled_start_at")
    private Instant scheduledStartAt;

    @Column(name = "scheduled_end_at")
    private Instant scheduledEndAt;

    @Column(name = "allocated_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal allocatedCost = BigDecimal.ZERO;

    @Column(name = "solo_estimated_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal soloEstimatedCost = BigDecimal.ZERO;

    @Column(name = "estimated_savings", nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedSavings = BigDecimal.ZERO;

    @Column(name = "distance_km", precision = 10, scale = 2)
    private BigDecimal distanceKm;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CooperativeProposal getProposal() { return proposal; }
    public void setProposal(CooperativeProposal proposal) { this.proposal = proposal; }
    public User getFarmer() { return farmer; }
    public void setFarmer(User farmer) { this.farmer = farmer; }
    public Farm getFarm() { return farm; }
    public void setFarm(Farm farm) { this.farm = farm; }
    public MachineryRequest getMachineryRequest() { return machineryRequest; }
    public void setMachineryRequest(MachineryRequest machineryRequest) { this.machineryRequest = machineryRequest; }
    public TransportationRequest getTransportationRequest() { return transportationRequest; }
    public void setTransportationRequest(TransportationRequest transportationRequest) { this.transportationRequest = transportationRequest; }
    public int getSequenceOrder() { return sequenceOrder; }
    public void setSequenceOrder(int sequenceOrder) { this.sequenceOrder = sequenceOrder; }
    public BigDecimal getAcreageShare() { return acreageShare; }
    public void setAcreageShare(BigDecimal acreageShare) { this.acreageShare = acreageShare; }
    public BigDecimal getWeightShareKg() { return weightShareKg; }
    public void setWeightShareKg(BigDecimal weightShareKg) { this.weightShareKg = weightShareKg; }
    public BigDecimal getScheduledHours() { return scheduledHours; }
    public void setScheduledHours(BigDecimal scheduledHours) { this.scheduledHours = scheduledHours; }
    public Instant getScheduledStartAt() { return scheduledStartAt; }
    public void setScheduledStartAt(Instant scheduledStartAt) { this.scheduledStartAt = scheduledStartAt; }
    public Instant getScheduledEndAt() { return scheduledEndAt; }
    public void setScheduledEndAt(Instant scheduledEndAt) { this.scheduledEndAt = scheduledEndAt; }
    public BigDecimal getAllocatedCost() { return allocatedCost; }
    public void setAllocatedCost(BigDecimal allocatedCost) { this.allocatedCost = allocatedCost; }
    public BigDecimal getSoloEstimatedCost() { return soloEstimatedCost; }
    public void setSoloEstimatedCost(BigDecimal soloEstimatedCost) { this.soloEstimatedCost = soloEstimatedCost; }
    public BigDecimal getEstimatedSavings() { return estimatedSavings; }
    public void setEstimatedSavings(BigDecimal estimatedSavings) { this.estimatedSavings = estimatedSavings; }
    public BigDecimal getDistanceKm() { return distanceKm; }
    public void setDistanceKm(BigDecimal distanceKm) { this.distanceKm = distanceKm; }
}
