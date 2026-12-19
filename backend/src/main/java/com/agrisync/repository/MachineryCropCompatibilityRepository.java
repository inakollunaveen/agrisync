package com.agrisync.repository;

import com.agrisync.entity.MachineryCropCompatibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MachineryCropCompatibilityRepository extends JpaRepository<MachineryCropCompatibility, Long> {
    List<MachineryCropCompatibility> findByMachineryId(Long machineryId);
    void deleteByMachineryId(Long machineryId);
}
