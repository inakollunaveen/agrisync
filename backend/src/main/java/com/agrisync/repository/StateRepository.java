package com.agrisync.repository;

import com.agrisync.entity.State;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StateRepository extends JpaRepository<State, Long> {
    List<State> findAllByOrderByNameAsc();
}
