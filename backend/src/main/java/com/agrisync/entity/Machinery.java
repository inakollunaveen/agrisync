package com.agrisync.entity;

import com.agrisync.enums.MachineryType;
import com.agrisync.enums.PricingUnit;
import com.agrisync.enums.VerificationStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "machinery")
public class Machinery extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "name", nullable = false, length = 140)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "machinery_type", nullable = false, length = 40)
    private MachineryType machineryType;

    @Column(name = "brand_model", length = 120)
    private String brandModel;

    @Column(name = "registration_number", unique = true, length = 60)
    private String registrationNumber;

    @Column(name = "working_capacity_acres_per_hour", nullable = false, precision = 8, scale = 2)
    private BigDecimal workingCapacityAcresPerHour;

    @Column(name = "price_per_unit", nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerUnit;

    @Enumerated(EnumType.STRING)
    @Column(name = "pricing_unit", nullable = false, length = 20)
    private PricingUnit pricingUnit;

    @Column(name = "mobilization_charge", nullable = false, precision = 12, scale = 2)
    private BigDecimal mobilizationCharge = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "village_id", nullable = false)
    private Village village;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 30)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Column(name = "verification_notes", length = 500)
    private String verificationNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_user_id")
    private User verifiedBy;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "machinery", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MachineryCropCompatibility> compatibleCrops = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public MachineryType getMachineryType() { return machineryType; }
    public void setMachineryType(MachineryType machineryType) { this.machineryType = machineryType; }
    public String getBrandModel() { return brandModel; }
    public void setBrandModel(String brandModel) { this.brandModel = brandModel; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public BigDecimal getWorkingCapacityAcresPerHour() { return workingCapacityAcresPerHour; }
    public void setWorkingCapacityAcresPerHour(BigDecimal workingCapacityAcresPerHour) { this.workingCapacityAcresPerHour = workingCapacityAcresPerHour; }
    public BigDecimal getPricePerUnit() { return pricePerUnit; }
    public void setPricePerUnit(BigDecimal pricePerUnit) { this.pricePerUnit = pricePerUnit; }
    public PricingUnit getPricingUnit() { return pricingUnit; }
    public void setPricingUnit(PricingUnit pricingUnit) { this.pricingUnit = pricingUnit; }
    public BigDecimal getMobilizationCharge() { return mobilizationCharge; }
    public void setMobilizationCharge(BigDecimal mobilizationCharge) { this.mobilizationCharge = mobilizationCharge; }
    public Village getVillage() { return village; }
    public void setVillage(Village village) { this.village = village; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public VerificationStatus getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(VerificationStatus verificationStatus) { this.verificationStatus = verificationStatus; }
    public String getVerificationNotes() { return verificationNotes; }
    public void setVerificationNotes(String verificationNotes) { this.verificationNotes = verificationNotes; }
    public User getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(User verifiedBy) { this.verifiedBy = verifiedBy; }
    public Instant getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(Instant verifiedAt) { this.verifiedAt = verifiedAt; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public List<MachineryCropCompatibility> getCompatibleCrops() { return compatibleCrops; }
    public void setCompatibleCrops(List<MachineryCropCompatibility> compatibleCrops) { this.compatibleCrops = compatibleCrops; }
}
