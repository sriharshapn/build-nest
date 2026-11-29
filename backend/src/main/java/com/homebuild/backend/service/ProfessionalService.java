package com.homebuild.backend.service;

import com.homebuild.backend.dto.*;
import com.homebuild.backend.entity.Professional;
import com.homebuild.backend.entity.ProfessionalProject;
import com.homebuild.backend.exception.ResourceNotFoundException;
import com.homebuild.backend.repository.ProfessionalRepository;
import com.homebuild.backend.service.recommendation.ProfessionalRecommendationEngine;
import com.homebuild.backend.service.recommendation.RuleBasedProfessionalRecommendationEngine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProfessionalService {

    private final ProfessionalRepository professionalRepository;
    private final ProfessionalRecommendationEngine recommendationEngine;

    public ProfessionalService(ProfessionalRepository professionalRepository,
                               ProfessionalRecommendationEngine recommendationEngine) {
        this.professionalRepository = professionalRepository;
        this.recommendationEngine = recommendationEngine;
    }

    public PagedResponse<ProfessionalResponse> getAllProfessionals(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("rating").descending());
        Page<ProfessionalResponse> mapped = professionalRepository.findAll(pageable)
                .map(RuleBasedProfessionalRecommendationEngine::toResponse);
        return PagedResponse.from(mapped);
    }

    public ProfessionalResponse getProfessionalById(Long id) {
        Professional prof = professionalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Professional", id));
        return RuleBasedProfessionalRecommendationEngine.toResponse(prof);
    }

    public PagedResponse<ProfessionalResponse> searchAndFilter(String city, String location, String category,
                                                               String specialization, Integer minExperience,
                                                               String availability, BigDecimal maxDailyRate,
                                                               BigDecimal maxProjectRate, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("experienceYears").descending());
        Page<ProfessionalResponse> mapped = professionalRepository.filterProfessionals(
                blankToNull(city), blankToNull(location), blankToNull(category),
                blankToNull(specialization), minExperience, blankToNull(availability),
                maxDailyRate, maxProjectRate, pageable
        ).map(RuleBasedProfessionalRecommendationEngine::toResponse);
        return PagedResponse.from(mapped);
    }

    public List<ProfessionalRecommendationResponse> recommendProfessionals(ProfessionalRecommendationRequest request) {
        List<Professional> candidates = professionalRepository.findAll();
        return recommendationEngine.recommend(request, candidates);
    }

    @Transactional
    public ProfessionalResponse createProfessional(ProfessionalRequest request) {
        Professional prof = new Professional();
        mapRequestToEntity(request, prof);
        Professional saved = professionalRepository.save(prof);
        return RuleBasedProfessionalRecommendationEngine.toResponse(saved);
    }

    @Transactional
    public ProfessionalResponse updateProfessional(Long id, ProfessionalRequest request) {
        Professional prof = professionalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Professional", id));
        mapRequestToEntity(request, prof);
        Professional saved = professionalRepository.save(prof);
        return RuleBasedProfessionalRecommendationEngine.toResponse(saved);
    }

    @Transactional
    public void deleteProfessional(Long id) {
        Professional prof = professionalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Professional", id));
        professionalRepository.delete(prof);
    }

    private void mapRequestToEntity(ProfessionalRequest req, Professional prof) {
        prof.setFullName(req.getFullName());
        prof.setCategory(req.getCategory().toUpperCase());
        prof.setSpecialization(req.getSpecialization());
        prof.setExperienceYears(req.getExperienceYears());
        prof.setQualification(req.getQualification());
        prof.setSkills(req.getSkills());
        prof.setDescription(req.getDescription());
        prof.setContactNumber(req.getContactNumber());
        prof.setEmail(req.getEmail());
        prof.setCity(req.getCity());
        prof.setLocation(req.getLocation());
        prof.setServiceAreas(req.getServiceAreas());
        prof.setAvailabilityStatus(req.getAvailabilityStatus() != null
                ? req.getAvailabilityStatus().toUpperCase() : "AVAILABLE");
        prof.setHourlyRate(req.getHourlyRate());
        prof.setDailyRate(req.getDailyRate());
        prof.setProjectRate(req.getProjectRate());
        prof.setRating(req.getRating() != null ? req.getRating() : 4.5);
        prof.setProfileImageUrl(req.getProfileImageUrl());

        prof.getPreviousProjects().clear();
        if (req.getPreviousProjects() != null) {
            for (ProfessionalProjectDto pd : req.getPreviousProjects()) {
                ProfessionalProject pp = new ProfessionalProject(
                        pd.getProjectTitle(), pd.getCity(), pd.getCompletionYear(),
                        pd.getProjectValue(), pd.getSummary());
                prof.addProject(pp);
            }
        }
    }

    private String blankToNull(String val) {
        return (val == null || val.isBlank()) ? null : val.trim();
    }
}
