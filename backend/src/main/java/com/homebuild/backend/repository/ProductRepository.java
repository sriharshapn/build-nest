package com.homebuild.backend.repository;

import com.homebuild.backend.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByProductNameContainingIgnoreCase(String name);

    List<Product> findByCategoryIgnoreCase(String category);

    @Query("SELECT p FROM Product p WHERE " +
            "LOWER(p.supplier.city) = LOWER(:city) AND " +
            "(:location IS NULL OR LOWER(p.supplier.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
            "p.stockQuantity > 0")
    List<Product> findAvailableInCity(@Param("city") String city, @Param("location") String location);

    @Query("SELECT p FROM Product p WHERE " +
            "(:name IS NULL OR LOWER(p.productName) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:category IS NULL OR LOWER(p.category) = LOWER(:category)) AND " +
            "(:colour IS NULL OR LOWER(p.colour) = LOWER(:colour)) AND " +
            "(:city IS NULL OR LOWER(p.supplier.city) = LOWER(:city)) AND " +
            "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR p.price <= :maxPrice)")
    Page<Product> filterProducts(@Param("name") String name,
                                 @Param("category") String category,
                                 @Param("colour") String colour,
                                 @Param("city") String city,
                                 @Param("minPrice") BigDecimal minPrice,
                                 @Param("maxPrice") BigDecimal maxPrice,
                                 Pageable pageable);
}
