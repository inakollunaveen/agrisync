package com.agrisync.repository;

import com.agrisync.entity.RoutingCache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.Optional;

public interface RoutingCacheRepository extends JpaRepository<RoutingCache, Long> {
    Optional<RoutingCache> findByOriginLatAndOriginLngAndDestLatAndDestLngAndProfile(
            BigDecimal originLat,
            BigDecimal originLng,
            BigDecimal destLat,
            BigDecimal destLng,
            String profile
    );
}
