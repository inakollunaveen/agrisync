package com.agrisync.repository;

import com.agrisync.entity.AgriculturalMarket;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AgriculturalMarketRepository extends JpaRepository<AgriculturalMarket, Long> {
    @EntityGraph(attributePaths = {"village", "village.mandal", "village.mandal.district"})
    List<AgriculturalMarket> findByActiveTrueOrderByNameAsc();

    @EntityGraph(attributePaths = {"village", "village.mandal", "village.mandal.district"})
    List<AgriculturalMarket> findAllByOrderByNameAsc();

    @EntityGraph(attributePaths = {"village", "village.mandal", "village.mandal.district"})
    Optional<AgriculturalMarket> findDetailedById(Long id);
}
