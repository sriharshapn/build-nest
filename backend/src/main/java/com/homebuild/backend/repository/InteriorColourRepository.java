package com.homebuild.backend.repository;

import com.homebuild.backend.entity.InteriorColour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InteriorColourRepository extends JpaRepository<InteriorColour, Long> {
    List<InteriorColour> findByCategoryIgnoreCase(String category);
    List<InteriorColour> findByColourNameContainingIgnoreCaseOrHexCodeContainingIgnoreCase(String name, String hex);
}
