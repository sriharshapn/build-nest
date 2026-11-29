package com.homebuild.backend.service;

import com.homebuild.backend.dto.InteriorDesignDto;
import com.homebuild.backend.dto.InteriorRecommendationRequest;
import com.homebuild.backend.dto.InteriorRecommendationResponse;
import com.homebuild.backend.dto.PagedResponse;
import com.homebuild.backend.entity.InteriorDesign;
import com.homebuild.backend.exception.ResourceNotFoundException;
import com.homebuild.backend.repository.InteriorDesignRepository;
import com.homebuild.backend.service.recommendation.InteriorRecommendationEngine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InteriorDesignService {

    private final InteriorDesignRepository interiorDesignRepository;
    private final InteriorRecommendationEngine recommendationEngine;

    public InteriorDesignService(InteriorDesignRepository interiorDesignRepository,
                                 InteriorRecommendationEngine recommendationEngine) {
        this.interiorDesignRepository = interiorDesignRepository;
        this.recommendationEngine = recommendationEngine;
    }

    public PagedResponse<InteriorDesign> getAllDesigns(int page, int size) {
        Page<InteriorDesign> designs = interiorDesignRepository.findAll(
                PageRequest.of(page, size, Sort.by("id").ascending()));
        return PagedResponse.from(designs);
    }

    public InteriorDesign getDesignById(Long id) {
        return interiorDesignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InteriorDesign", id));
    }

    @Transactional
    public InteriorDesign createDesign(InteriorDesignDto dto) {
        InteriorDesign design = new InteriorDesign();
        design.setDesignName(dto.getDesignName());
        design.setRoomType(dto.getRoomType().toUpperCase());
        design.setInteriorStyle(dto.getInteriorStyle().toUpperCase());
        design.setFlooringType(dto.getFlooringType().toUpperCase());
        design.setFlooringColour(dto.getFlooringColour().toUpperCase());
        design.setWallPaintColours(dto.getWallPaintColours());
        design.setFurnitureRecommendations(dto.getFurnitureRecommendations());
        design.setWoodworkDesign(dto.getWoodworkDesign());
        design.setLightingSuggestions(dto.getLightingSuggestions());
        design.setDecorSuggestions(dto.getDecorSuggestions());
        design.setRecommendedMaterials(dto.getRecommendedMaterials());
        design.setMinBudget(dto.getMinBudget());
        design.setMaxBudget(dto.getMaxBudget());
        design.setBudgetRangeLabel(dto.getBudgetRangeLabel());
        design.setDescription(dto.getDescription());
        if (dto.getDesignImageUrls() != null) {
            design.setDesignImageUrls(dto.getDesignImageUrls());
        }
        return interiorDesignRepository.save(design);
    }

    public List<InteriorRecommendationResponse> recommendDesigns(InteriorRecommendationRequest request) {
        List<InteriorDesign> allDesigns = interiorDesignRepository.findAll();
        return recommendationEngine.recommend(request, allDesigns);
    }
}
