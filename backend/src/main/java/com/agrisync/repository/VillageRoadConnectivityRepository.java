package com.agrisync.repository;

import com.agrisync.entity.VillageRoadConnectivity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VillageRoadConnectivityRepository extends JpaRepository<VillageRoadConnectivity, Long> {
    Optional<VillageRoadConnectivity> findByFromVillageIdAndToVillageId(Long fromVillageId, Long toVillageId);

    @EntityGraph(attributePaths = {"fromVillage", "toVillage"})
    List<VillageRoadConnectivity> findAllByOrderByIdAsc();
}
