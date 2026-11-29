package com.homebuild.backend.service;

import com.homebuild.backend.dto.BlueprintDto;
import com.homebuild.backend.dto.BlueprintRecommendationResponse;
import com.homebuild.backend.dto.BlueprintRequestDto;
import com.homebuild.backend.dto.PagedResponse;
import com.homebuild.backend.entity.Blueprint;
import com.homebuild.backend.entity.BlueprintRequest;
import com.homebuild.backend.exception.ResourceNotFoundException;
import com.homebuild.backend.repository.BlueprintRepository;
import com.homebuild.backend.repository.BlueprintRequestRepository;
import com.homebuild.backend.service.recommendation.BlueprintRecommendationEngine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BlueprintService {

    private final BlueprintRepository blueprintRepository;
    private final BlueprintRequestRepository blueprintRequestRepository;
    private final BlueprintRecommendationEngine recommendationEngine;

    public BlueprintService(BlueprintRepository blueprintRepository,
                            BlueprintRequestRepository blueprintRequestRepository,
                            BlueprintRecommendationEngine recommendationEngine) {
        this.blueprintRepository = blueprintRepository;
        this.blueprintRequestRepository = blueprintRequestRepository;
        this.recommendationEngine = recommendationEngine;
    }

    public PagedResponse<Blueprint> getAllBlueprints(int page, int size) {
        Page<Blueprint> blueprints = blueprintRepository.findAll(
                PageRequest.of(page, size, Sort.by("id").ascending()));
        return PagedResponse.from(blueprints);
    }

    public Blueprint getBlueprintById(Long id) {
        return blueprintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blueprint", id));
    }

    @Transactional
    public Blueprint createBlueprint(BlueprintDto dto) {
        Blueprint bp = new Blueprint();
        bp.setBlueprintName(dto.getBlueprintName());
        bp.setPlotDimensions(dto.getPlotDimensions());
        bp.setPlotLengthFt(dto.getPlotLengthFt());
        bp.setPlotWidthFt(dto.getPlotWidthFt());
        bp.setBuiltUpAreaSqFt(dto.getBuiltUpAreaSqFt());
        bp.setFloors(dto.getFloors());
        bp.setBedrooms(dto.getBedrooms());
        bp.setBathrooms(dto.getBathrooms());
        bp.setKitchenType(dto.getKitchenType());
        bp.setHasLivingRoom(dto.getHasLivingRoom());
        bp.setHasParking(dto.getHasParking());
        bp.setHasBalcony(dto.getHasBalcony());
        bp.setPreferredOrientation(dto.getPreferredOrientation());
        bp.setRoomLayoutDetails(dto.getRoomLayoutDetails());
        bp.setArchitecturalStyle(dto.getArchitecturalStyle().toUpperCase());
        bp.setEstimatedCost(dto.getEstimatedCost());
        bp.setBlueprintImageUrl(dto.getBlueprintImageUrl());
        bp.setBlueprintFileUrl(dto.getBlueprintFileUrl());
        bp.setDescription(dto.getDescription());
        return blueprintRepository.save(bp);
    }

    @Transactional
    public BlueprintRequest saveBlueprintRequest(BlueprintRequestDto dto) {
        BlueprintRequest req = new BlueprintRequest();
        req.setPlotLengthFt(dto.getPlotLengthFt());
        req.setPlotWidthFt(dto.getPlotWidthFt());
        req.setTotalPlotAreaSqFt(dto.getTotalPlotAreaSqFt() != null
                ? dto.getTotalPlotAreaSqFt()
                : dto.getPlotLengthFt() * dto.getPlotWidthFt());
        req.setFloors(dto.getFloors());
        req.setBedrooms(dto.getBedrooms());
        req.setBathrooms(dto.getBathrooms());
        req.setKitchenType(dto.getKitchenType());
        req.setLivingRoomRequired(dto.getLivingRoomRequired());
        req.setParkingRequired(dto.getParkingRequired());
        req.setBalconyRequired(dto.getBalconyRequired());
        req.setBudget(dto.getBudget());
        req.setPreferredArchitecturalStyle(dto.getPreferredArchitecturalStyle());
        req.setSpecialRequirements(dto.getSpecialRequirements());
        req.setPreferredOrientation(dto.getPreferredOrientation());
        req.setCreatedAt(LocalDateTime.now());
        return blueprintRequestRepository.save(req);
    }

    @Transactional
    public List<BlueprintRecommendationResponse> recommendBlueprints(BlueprintRequestDto dto) {
        saveBlueprintRequest(dto);
        List<Blueprint> allBlueprints = blueprintRepository.findAll();
        return recommendationEngine.recommend(dto, allBlueprints);
    }

    public List<BlueprintRequest> getAllBlueprintRequests() {
        return blueprintRequestRepository.findAll(Sort.by("createdAt").descending());
    }
}
