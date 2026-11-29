package com.homebuild.backend.repository;

import com.homebuild.backend.entity.Professional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProfessionalRepository extends JpaRepository<Professional, Long> {

    @Query("SELECT p FROM Professional p WHERE " +
            "(:city IS NULL OR LOWER(p.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
            "(:location IS NULL OR LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
            "(:category IS NULL OR LOWER(p.category) = LOWER(:category)) AND " +
            "(:specialization IS NULL OR LOWER(p.specialization) LIKE LOWER(CONCAT('%', :specialization, '%'))) AND " +
            "(:minExperience IS NULL OR p.experienceYears >= :minExperience) AND " +
            "(:availability IS NULL OR LOWER(p.availabilityStatus) = LOWER(:availability)) AND " +
            "(:maxDailyRate IS NULL OR p.dailyRate <= :maxDailyRate) AND " +
            "(:maxProjectRate IS NULL OR p.projectRate <= :maxProjectRate)")
    Page<Professional> filterProfessionals(@Param("city") String city,
                                           @Param("location") String location,
                                           @Param("category") String category,
                                           @Param("specialization") String specialization,
                                           @Param("minExperience") Integer minExperience,
                                           @Param("availability") String availability,
                                           @Param("maxDailyRate") BigDecimal maxDailyRate,
                                           @Param("maxProjectRate") BigDecimal maxProjectRate,
                                           Pageable pageable);

    List<Professional> findByCategoryIgnoreCase(String category);
}
