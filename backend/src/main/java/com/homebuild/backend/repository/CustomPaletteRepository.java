package com.homebuild.backend.repository;

import com.homebuild.backend.entity.CustomPalette;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomPaletteRepository extends JpaRepository<CustomPalette, Long> {
    List<CustomPalette> findByUserIdOrderByUpdatedAtDesc(Long userId);
    List<CustomPalette> findAllByOrderByUpdatedAtDesc();
}
