package com.homebuild.backend.repository;

import com.homebuild.backend.entity.Land;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface LandRepository extends JpaRepository<Land, Long> {

    Page<Land> findByAvailabilityStatusIgnoreCase(String availabilityStatus, Pageable pageable);

    @Query("SELECT l FROM Land l WHERE " +
            "(:city IS NULL OR LOWER(l.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
            "(:location IS NULL OR LOWER(l.location) LIKE LOWER(CONCAT('%', :location, '%')))")
    List<Land> searchByCityOrLocation(@Param("city") String city, @Param("location") String location);

    @Query("SELECT l FROM Land l WHERE " +
            "(:city IS NULL OR LOWER(l.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
            "(:location IS NULL OR LOWER(l.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
            "(:landType IS NULL OR LOWER(l.landType) = LOWER(:landType)) AND " +
            "(:status IS NULL OR LOWER(l.availabilityStatus) = LOWER(:status)) AND " +
            "(:minPrice IS NULL OR l.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR l.price <= :maxPrice) AND " +
            "(:minArea IS NULL OR l.plotAreaSqFt >= :minArea) AND " +
            "(:maxArea IS NULL OR l.plotAreaSqFt <= :maxArea)")
    Page<Land> filterLands(@Param("city") String city,
                           @Param("location") String location,
                           @Param("landType") String landType,
                           @Param("status") String status,
                           @Param("minPrice") BigDecimal minPrice,
                           @Param("maxPrice") BigDecimal maxPrice,
                           @Param("minArea") Double minArea,
                           @Param("maxArea") Double maxArea,
                           Pageable pageable);
}
