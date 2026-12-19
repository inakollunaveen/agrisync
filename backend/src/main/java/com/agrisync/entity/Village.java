package com.agrisync.entity;

import com.agrisync.enums.RoadAccessibility;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "villages", uniqueConstraints = @UniqueConstraint(columnNames = {"mandal_id", "name"}))
public class Village extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mandal_id", nullable = false)
    private Mandal mandal;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "latitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", nullable = false, precision = 10, scale = 7)
    private BigDecimal longitude;

    @Enumerated(EnumType.STRING)
    @Column(name = "road_accessibility", nullable = false, length = 30)
    private RoadAccessibility roadAccessibility = RoadAccessibility.PAVED_ALL_WEATHER;

    @Column(name = "pincode", length = 10)
    private String pincode;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Mandal getMandal() { return mandal; }
    public void setMandal(Mandal mandal) { this.mandal = mandal; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public RoadAccessibility getRoadAccessibility() { return roadAccessibility; }
    public void setRoadAccessibility(RoadAccessibility roadAccessibility) { this.roadAccessibility = roadAccessibility; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
}
