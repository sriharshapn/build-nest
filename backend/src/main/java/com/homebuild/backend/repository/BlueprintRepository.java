package com.homebuild.backend.repository;

import com.homebuild.backend.entity.Blueprint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlueprintRepository extends JpaRepository<Blueprint, Long> {
    List<Blueprint> findByArchitecturalStyleIgnoreCase(String architecturalStyle);
}
