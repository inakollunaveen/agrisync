package com.agrisync.repository;

import com.agrisync.entity.Mandal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MandalRepository extends JpaRepository<Mandal, Long> {
    List<Mandal> findByDistrictIdOrderByNameAsc(Long districtId);
}
