package com.agrisync.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "machinery_crop_compatibility", uniqueConstraints = @UniqueConstraint(columnNames = {"machinery_id", "crop_type"}))
public class MachineryCropCompatibility extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "machinery_id", nullable = false)
    private Machinery machinery;

    @Column(name = "crop_type", nullable = false, length = 80)
    private String cropType;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Machinery getMachinery() { return machinery; }
    public void setMachinery(Machinery machinery) { this.machinery = machinery; }
    public String getCropType() { return cropType; }
    public void setCropType(String cropType) { this.cropType = cropType; }
}
