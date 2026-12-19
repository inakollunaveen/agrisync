package com.agrisync.repository;

import com.agrisync.entity.Village;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VillageRepository extends JpaRepository<Village, Long> {
    @EntityGraph(attributePaths = {"mandal", "mandal.district", "mandal.district.state"})
    List<Village> findByMandalIdOrderByNameAsc(Long mandalId);

    @EntityGraph(attributePaths = {"mandal", "mandal.district", "mandal.district.state"})
    List<Village> findAllByOrderByNameAsc();

    @EntityGraph(attributePaths = {"mandal", "mandal.district", "mandal.district.state"})
    Optional<Village> findDetailedById(Long id);

    boolean existsByMandalIdAndNameIgnoreCase(Long mandalId, String name);
}
