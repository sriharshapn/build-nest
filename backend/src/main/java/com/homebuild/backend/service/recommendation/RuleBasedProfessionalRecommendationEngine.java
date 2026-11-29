package com.homebuild.backend.service.recommendation;

import com.homebuild.backend.dto.ProfessionalProjectDto;
import com.homebuild.backend.dto.ProfessionalRecommendationRequest;
import com.homebuild.backend.dto.ProfessionalRecommendationResponse;
import com.homebuild.backend.dto.ProfessionalResponse;
import com.homebuild.backend.entity.Professional;
import com.homebuild.backend.entity.ProfessionalProject;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class RuleBasedProfessionalRecommendationEngine implements ProfessionalRecommendationEngine {

    @Override
    public List<ProfessionalRecommendationResponse> recommend(ProfessionalRecommendationRequest request, List<Professional> candidates) {
        List<ProfessionalRecommendationResponse> results = new ArrayList<>();

        for (Professional prof : candidates) {
            int score = 0;
            List<String> reasons = new ArrayList<>();

            // 1. Category / profession match (up to 30 points)
            if (request.getCategory() != null && !request.getCategory().isBlank()) {
                if (prof.getCategory().equalsIgnoreCase(request.getCategory())) {
                    score += 30;
                    reasons.add("Matches requested profession: " + prof.getCategory());
                } else {
                    continue;
                }
            } else {
                score += 10;
            }

            // 2. City & location match (up to 25 points)
            if (request.getCity() != null && !request.getCity().isBlank()
                    && prof.getCity().equalsIgnoreCase(request.getCity())) {
                score += 18;
                reasons.add("Based in " + prof.getCity());
            }
            if (request.getLocation() != null && !request.getLocation().isBlank()
                    && (prof.getLocation().toLowerCase().contains(request.getLocation().toLowerCase())
                    || (prof.getServiceAreas() != null && prof.getServiceAreas().toLowerCase().contains(request.getLocation().toLowerCase())))) {
                score += 7;
                reasons.add("Serves " + request.getLocation());
            }

            // 3. Availability (up to 15 points)
            if ("AVAILABLE".equalsIgnoreCase(prof.getAvailabilityStatus())) {
                score += 15;
                reasons.add("Currently available");
            } else if (Boolean.TRUE.equals(request.getAvailableOnly())) {
                continue;
            }

            // 4. Experience & Rating (up to 15 points)
            if (request.getMinExperienceYears() == null || prof.getExperienceYears() >= request.getMinExperienceYears()) {
                score += 10;
                reasons.add(prof.getExperienceYears() + " years of experience");
            }
            if (prof.getRating() != null && prof.getRating() >= 4.5) {
                score += 5;
                reasons.add("High rating (" + prof.getRating() + "/5.0)");
            }

            // 5. Budget & Specialization (up to 15 points)
            if (request.getMaxBudget() != null && prof.getProjectRate() != null
                    && prof.getProjectRate().compareTo(request.getMaxBudget()) <= 0) {
                score += 8;
                reasons.add("Project rate within budget");
            }
            if (request.getSpecialization() != null && !request.getSpecialization().isBlank()
                    && prof.getSpecialization().toLowerCase().contains(request.getSpecialization().toLowerCase())) {
                score += 7;
                reasons.add("Specializes in " + prof.getSpecialization());
            }

            results.add(new ProfessionalRecommendationResponse(Math.min(score, 100), reasons, toResponse(prof)));
        }

        results.sort(Comparator.comparingInt(ProfessionalRecommendationResponse::getMatchScore).reversed());
        return results.stream().limit(10).toList();
    }

    public static ProfessionalResponse toResponse(Professional prof) {
        ProfessionalResponse dto = new ProfessionalResponse();
        dto.setId(prof.getId());
        dto.setFullName(prof.getFullName());
        dto.setCategory(prof.getCategory());
        dto.setSpecialization(prof.getSpecialization());
        dto.setExperienceYears(prof.getExperienceYears());
        dto.setQualification(prof.getQualification());
        dto.setSkills(prof.getSkills());
        dto.setDescription(prof.getDescription());
        dto.setContactNumber(prof.getContactNumber());
        dto.setEmail(prof.getEmail());
        dto.setCity(prof.getCity());
        dto.setLocation(prof.getLocation());
        dto.setServiceAreas(prof.getServiceAreas());
        dto.setAvailabilityStatus(prof.getAvailabilityStatus());
        dto.setHourlyRate(prof.getHourlyRate());
        dto.setDailyRate(prof.getDailyRate());
        dto.setProjectRate(prof.getProjectRate());
        dto.setRating(prof.getRating());
        dto.setProfileImageUrl(prof.getProfileImageUrl());
        if (prof.getPreviousProjects() != null) {
            List<ProfessionalProjectDto> projectDtos = new ArrayList<>();
            for (ProfessionalProject p : prof.getPreviousProjects()) {
                ProfessionalProjectDto pd = new ProfessionalProjectDto();
                pd.setId(p.getId());
                pd.setProjectTitle(p.getProjectTitle());
                pd.setCity(p.getCity());
                pd.setCompletionYear(p.getCompletionYear());
                pd.setProjectValue(p.getProjectValue());
                pd.setSummary(p.getSummary());
                projectDtos.add(pd);
            }
            dto.setPreviousProjects(projectDtos);
        }
        return dto;
    }
}
