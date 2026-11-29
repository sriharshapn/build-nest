package com.homebuild.backend.repository;

import com.homebuild.backend.entity.CustomFloorPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomFloorPlanRepository extends JpaRepository<CustomFloorPlan, Long> {
    List<CustomFloorPlan> findByUserIdOrderByUpdatedAtDesc(Long userId);
    List<CustomFloorPlan> findAllByOrderByUpdatedAtDesc();
}
