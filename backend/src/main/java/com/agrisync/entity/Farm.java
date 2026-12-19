package com.agrisync.entity;

import com.agrisync.enums.RoadAccessibility;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "farms")
public class Farm extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farmer_id", nullable = false)
    private User farmer;

    @Column(name = "farm_name", nullable = false, length = 120)
    private String farmName;

    @Column(name = "crop_type", nullable = false, length = 80)
    private String cropType;

    @Column(name = "acreage", nullable = false, precision = 10, scale = 2)
    private BigDecimal acreage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "village_id", nullable = false)
    private Village village;

    @Enumerated(EnumType.STRING)
    @Column(name = "road_accessibility", nullable = false, length = 30)
    private RoadAccessibility roadAccessibility = RoadAccessibility.PAVED_ALL_WEATHER;

    @Column(name = "survey_number", length = 60)
    private String surveyNumber;

    @Column(name = "soil_type", length = 60)
    private String soilType;

    @Column(name = "irrigation_source", length = 60)
    private String irrigationSource;

    @Column(name = "sharing_allowed", nullable = false)
    private boolean sharingAllowed = true;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getFarmer() { return farmer; }
    public void setFarmer(User farmer) { this.farmer = farmer; }
    public String getFarmName() { return farmName; }
    public void setFarmName(String farmName) { this.farmName = farmName; }
    public String getCropType() { return cropType; }
    public void setCropType(String cropType) { this.cropType = cropType; }
    public BigDecimal getAcreage() { return acreage; }
    public void setAcreage(BigDecimal acreage) { this.acreage = acreage; }
    public Village getVillage() { return village; }
    public void setVillage(Village village) { this.village = village; }
    public RoadAccessibility getRoadAccessibility() { return roadAccessibility; }
    public void setRoadAccessibility(RoadAccessibility roadAccessibility) { this.roadAccessibility = roadAccessibility; }
    public String getSurveyNumber() { return surveyNumber; }
    public void setSurveyNumber(String surveyNumber) { this.surveyNumber = surveyNumber; }
    public String getSoilType() { return soilType; }
    public void setSoilType(String soilType) { this.soilType = soilType; }
    public String getIrrigationSource() { return irrigationSource; }
    public void setIrrigationSource(String irrigationSource) { this.irrigationSource = irrigationSource; }
    public boolean isSharingAllowed() { return sharingAllowed; }
    public void setSharingAllowed(boolean sharingAllowed) { this.sharingAllowed = sharingAllowed; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
