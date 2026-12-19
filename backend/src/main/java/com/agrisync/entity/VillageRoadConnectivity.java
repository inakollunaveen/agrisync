package com.agrisync.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "village_road_connectivity", uniqueConstraints = @UniqueConstraint(columnNames = {"from_village_id", "to_village_id"}))
public class VillageRoadConnectivity extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "from_village_id", nullable = false)
    private Village fromVillage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "to_village_id", nullable = false)
    private Village toVillage;

    @Column(name = "is_connected", nullable = false)
    private boolean connected = true;

    @Column(name = "road_type", nullable = false, length = 40)
    private String roadType = "PAVED_SINGLE_LANE";

    @Column(name = "heavy_machinery_accessible", nullable = false)
    private boolean heavyMachineryAccessible = true;

    @Column(name = "max_vehicle_weight_kg", precision = 10, scale = 2)
    private BigDecimal maxVehicleWeightKg;

    @Column(name = "notes", length = 255)
    private String notes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Village getFromVillage() { return fromVillage; }
    public void setFromVillage(Village fromVillage) { this.fromVillage = fromVillage; }
    public Village getToVillage() { return toVillage; }
    public void setToVillage(Village toVillage) { this.toVillage = toVillage; }
    public boolean isConnected() { return connected; }
    public void setConnected(boolean connected) { this.connected = connected; }
    public String getRoadType() { return roadType; }
    public void setRoadType(String roadType) { this.roadType = roadType; }
    public boolean isHeavyMachineryAccessible() { return heavyMachineryAccessible; }
    public void setHeavyMachineryAccessible(boolean heavyMachineryAccessible) { this.heavyMachineryAccessible = heavyMachineryAccessible; }
    public BigDecimal getMaxVehicleWeightKg() { return maxVehicleWeightKg; }
    public void setMaxVehicleWeightKg(BigDecimal maxVehicleWeightKg) { this.maxVehicleWeightKg = maxVehicleWeightKg; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
