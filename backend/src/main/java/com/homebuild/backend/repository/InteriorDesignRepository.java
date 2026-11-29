package com.homebuild.backend.repository;

import com.homebuild.backend.entity.InteriorDesign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InteriorDesignRepository extends JpaRepository<InteriorDesign, Long> {
    List<InteriorDesign> findByRoomTypeIgnoreCase(String roomType);
    List<InteriorDesign> findByInteriorStyleIgnoreCase(String interiorStyle);
}
