package com.homebuild.backend.service;

import com.homebuild.backend.dto.LandRequest;
import com.homebuild.backend.dto.PagedResponse;
import com.homebuild.backend.entity.Land;
import com.homebuild.backend.exception.ResourceNotFoundException;
import com.homebuild.backend.repository.LandRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class LandService {

    private final LandRepository landRepository;

    public LandService(LandRepository landRepository) {
        this.landRepository = landRepository;
    }

    public PagedResponse<Land> getAllAvailableLands(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        Page<Land> lands = landRepository.findByAvailabilityStatusIgnoreCase("AVAILABLE", pageable);
        return PagedResponse.from(lands);
    }

    public Land getLandById(Long id) {
        return landRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Land", id));
    }

    public List<Land> searchLands(String city, String location) {
        return landRepository.searchByCityOrLocation(blankToNull(city), blankToNull(location));
    }

    public PagedResponse<Land> filterLands(String city, String location, String landType, String status,
                                           BigDecimal minPrice, BigDecimal maxPrice,
                                           Double minArea, Double maxArea,
                                           int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("price").ascending());
        Page<Land> filtered = landRepository.filterLands(
                blankToNull(city), blankToNull(location), blankToNull(landType), blankToNull(status),
                minPrice, maxPrice, minArea, maxArea, pageable);
        return PagedResponse.from(filtered);
    }

    @Transactional
    public Land createLand(LandRequest request) {
        Land land = new Land();
        mapRequestToEntity(request, land);
        land.setDateListed(LocalDate.now());
        return landRepository.save(land);
    }

    @Transactional
    public Land updateLand(Long id, LandRequest request) {
        Land land = getLandById(id);
        mapRequestToEntity(request, land);
        return landRepository.save(land);
    }

    @Transactional
    public Land updateAvailabilityStatus(Long id, String status) {
        Land land = getLandById(id);
        land.setAvailabilityStatus(status.toUpperCase());
        return landRepository.save(land);
    }

    @Transactional
    public void deleteLand(Long id) {
        Land land = getLandById(id);
        landRepository.delete(land);
    }

    private void mapRequestToEntity(LandRequest req, Land land) {
        land.setTitle(req.getTitle());
        land.setLocation(req.getLocation());
        land.setCity(req.getCity());
        land.setState(req.getState());
        land.setAddress(req.getAddress());
        land.setLatitude(req.getLatitude());
        land.setLongitude(req.getLongitude());
        land.setPlotAreaSqFt(req.getPlotAreaSqFt());
        land.setPrice(req.getPrice());

        if (req.getPricePerSqFt() != null) {
            land.setPricePerSqFt(req.getPricePerSqFt());
        } else {
            BigDecimal computed = req.getPrice().divide(
                    BigDecimal.valueOf(req.getPlotAreaSqFt()), 2, RoundingMode.HALF_UP);
            land.setPricePerSqFt(computed);
        }

        land.setLandType(req.getLandType().toUpperCase());
        land.setDescription(req.getDescription());
        land.setAvailabilityStatus(req.getAvailabilityStatus() != null
                ? req.getAvailabilityStatus().toUpperCase() : "AVAILABLE");
        land.setSellerName(req.getSellerName());
        land.setSellerPhone(req.getSellerPhone());
        land.setSellerEmail(req.getSellerEmail());
        if (req.getImageUrls() != null) {
            land.setImageUrls(req.getImageUrls());
        }
    }

    private String blankToNull(String val) {
        return (val == null || val.isBlank()) ? null : val.trim();
    }
}
