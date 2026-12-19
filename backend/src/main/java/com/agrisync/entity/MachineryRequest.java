package com.agrisync.entity;

import com.agrisync.enums.MachineryType;
import com.agrisync.enums.RequestStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "machinery_requests")
public class MachineryRequest extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farmer_id", nullable = false)
    private User farmer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farm_id", nullable = false)
    private Farm farm;

    @Enumerated(EnumType.STRING)
    @Column(name = "machinery_type", nullable = false, length = 40)
    private MachineryType machineryType;

    @Column(name = "crop_type", nullable = false, length = 80)
    private String cropType;

    @Column(name = "acreage", nullable = false, precision = 10, scale = 2)
    private BigDecimal acreage;

    @Column(name = "preferred_start_date", nullable = false)
    private LocalDate preferredStartDate;

    @Column(name = "preferred_end_date", nullable = false)
    private LocalDate preferredEndDate;

    @Column(name = "deadline_date", nullable = false)
    private LocalDate deadlineDate;

    @Column(name = "sharing_allowed", nullable = false)
    private boolean sharingAllowed = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private RequestStatus status = RequestStatus.OPEN;

    @Column(name = "notes", length = 500)
    private String notes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getFarmer() { return farmer; }
    public void setFarmer(User farmer) { this.farmer = farmer; }
    public Farm getFarm() { return farm; }
    public void setFarm(Farm farm) { this.farm = farm; }
    public MachineryType getMachineryType() { return machineryType; }
    public void setMachineryType(MachineryType machineryType) { this.machineryType = machineryType; }
    public String getCropType() { return cropType; }
    public void setCropType(String cropType) { this.cropType = cropType; }
    public BigDecimal getAcreage() { return acreage; }
    public void setAcreage(BigDecimal acreage) { this.acreage = acreage; }
    public LocalDate getPreferredStartDate() { return preferredStartDate; }
    public void setPreferredStartDate(LocalDate preferredStartDate) { this.preferredStartDate = preferredStartDate; }
    public LocalDate getPreferredEndDate() { return preferredEndDate; }
    public void setPreferredEndDate(LocalDate preferredEndDate) { this.preferredEndDate = preferredEndDate; }
    public LocalDate getDeadlineDate() { return deadlineDate; }
    public void setDeadlineDate(LocalDate deadlineDate) { this.deadlineDate = deadlineDate; }
    public boolean isSharingAllowed() { return sharingAllowed; }
    public void setSharingAllowed(boolean sharingAllowed) { this.sharingAllowed = sharingAllowed; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
