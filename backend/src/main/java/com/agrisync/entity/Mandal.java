package com.agrisync.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "mandals", uniqueConstraints = @UniqueConstraint(columnNames = {"district_id", "name"}))
public class Mandal extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "district_id", nullable = false)
    private District district;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public District getDistrict() { return district; }
    public void setDistrict(District district) { this.district = district; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
