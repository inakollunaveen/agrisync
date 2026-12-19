package com.agrisync.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "routing_cache", uniqueConstraints = @UniqueConstraint(columnNames = {"origin_lat", "origin_lng", "dest_lat", "dest_lng", "profile"}))
public class RoutingCache extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "origin_lat", nullable = false, precision = 10, scale = 7)
    private BigDecimal originLat;

    @Column(name = "origin_lng", nullable = false, precision = 10, scale = 7)
    private BigDecimal originLng;

    @Column(name = "dest_lat", nullable = false, precision = 10, scale = 7)
    private BigDecimal destLat;

    @Column(name = "dest_lng", nullable = false, precision = 10, scale = 7)
    private BigDecimal destLng;

    @Column(name = "profile", nullable = false, length = 40)
    private String profile = "driving-car";

    @Column(name = "distance_km", nullable = false, precision = 10, scale = 3)
    private BigDecimal distanceKm;

    @Column(name = "duration_minutes", nullable = false, precision = 10, scale = 2)
    private BigDecimal durationMinutes;

    @Column(name = "provider", nullable = false, length = 40)
    private String provider = "OPENROUTESERVICE";

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getOriginLat() { return originLat; }
    public void setOriginLat(BigDecimal originLat) { this.originLat = originLat; }
    public BigDecimal getOriginLng() { return originLng; }
    public void setOriginLng(BigDecimal originLng) { this.originLng = originLng; }
    public BigDecimal getDestLat() { return destLat; }
    public void setDestLat(BigDecimal destLat) { this.destLat = destLat; }
    public BigDecimal getDestLng() { return destLng; }
    public void setDestLng(BigDecimal destLng) { this.destLng = destLng; }
    public String getProfile() { return profile; }
    public void setProfile(String profile) { this.profile = profile; }
    public BigDecimal getDistanceKm() { return distanceKm; }
    public void setDistanceKm(BigDecimal distanceKm) { this.distanceKm = distanceKm; }
    public BigDecimal getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(BigDecimal durationMinutes) { this.durationMinutes = durationMinutes; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
}
