package com.homebuild.backend.controller;

import com.homebuild.backend.dto.CombinationViewDto;
import com.homebuild.backend.entity.InteriorDesign;
import com.homebuild.backend.entity.UserAction;
import com.homebuild.backend.exception.BadRequestException;
import com.homebuild.backend.exception.ResourceNotFoundException;
import com.homebuild.backend.repository.InteriorDesignRepository;
import com.homebuild.backend.repository.UserActionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class CombinationController {

    private final InteriorDesignRepository designRepository;
    private final UserActionRepository userActionRepository;

    public CombinationController(InteriorDesignRepository designRepository,
                                 UserActionRepository userActionRepository) {
        this.designRepository = designRepository;
        this.userActionRepository = userActionRepository;
    }

    @GetMapping("/combinations")
    public List<CombinationViewDto> listCombinations(
            @RequestParam(required = false) String room,
            @RequestParam(required = false) String style) {
        String normRoom = normalizeRoom(room);
        String normStyle = normalizeStyle(style);

        return designRepository.findAll(Sort.by("id").ascending()).stream()
                .filter(d -> normRoom == null || d.getRoomType().equalsIgnoreCase(normRoom))
                .filter(d -> normStyle == null || d.getInteriorStyle().equalsIgnoreCase(normStyle))
                .map(CombinationViewDto::from)
                .toList();
    }

    @GetMapping("/combinations/{id}")
    public Map<String, Object> getCombinationDetail(@PathVariable Long id) {
        InteriorDesign design = designRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Combination", id));

        List<CombinationViewDto> more = designRepository.findByRoomTypeIgnoreCase(design.getRoomType()).stream()
                .filter(d -> !d.getId().equals(id))
                .limit(3)
                .map(CombinationViewDto::from)
                .toList();

        return Map.of(
                "combination", CombinationViewDto.from(design),
                "more", more
        );
    }

    @PostMapping("/combinations/{id}/{kind}")
    @Transactional
    public ResponseEntity<Map<String, Boolean>> toggleAction(
            @PathVariable Long id,
            @PathVariable String kind,
            @RequestParam Long userId) {
        if (!"save".equalsIgnoreCase(kind) && !"like".equalsIgnoreCase(kind)) {
            throw new BadRequestException("Action kind must be 'save' or 'like'");
        }
        if (!designRepository.existsById(id)) {
            throw new ResourceNotFoundException("Combination", id);
        }

        String normalizedKind = kind.toLowerCase();
        Optional<UserAction> existing = userActionRepository
                .findByUserIdAndDesignIdAndKind(userId, id, normalizedKind);

        boolean on;
        if (existing.isPresent()) {
            userActionRepository.delete(existing.get());
            on = false;
        } else {
            userActionRepository.save(new UserAction(userId, id, normalizedKind));
            on = true;
        }
        return ResponseEntity.ok(Map.of("on", on));
    }

    @GetMapping("/users/{userId}/marks")
    public Map<String, List<Long>> getUserMarks(@PathVariable Long userId) {
        List<UserAction> actions = userActionRepository.findByUserId(userId);
        List<Long> saveIds = actions.stream()
                .filter(a -> "save".equals(a.getKind()))
                .map(UserAction::getDesignId)
                .toList();
        List<Long> likeIds = actions.stream()
                .filter(a -> "like".equals(a.getKind()))
                .map(UserAction::getDesignId)
                .toList();
        return Map.of("save", saveIds, "like", likeIds);
    }

    @GetMapping("/users/{userId}/my-space")
    public Map<String, List<CombinationViewDto>> getMySpace(@PathVariable Long userId) {
        List<Long> savedIds = userActionRepository.findByUserIdAndKind(userId, "save")
                .stream().map(UserAction::getDesignId).toList();
        List<Long> likedIds = userActionRepository.findByUserIdAndKind(userId, "like")
                .stream().map(UserAction::getDesignId).toList();

        List<CombinationViewDto> saved = savedIds.isEmpty() ? List.of() :
                designRepository.findAllById(savedIds).stream().map(CombinationViewDto::from).toList();
        List<CombinationViewDto> liked = likedIds.isEmpty() ? List.of() :
                designRepository.findAllById(likedIds).stream().map(CombinationViewDto::from).toList();

        return Map.of("saved", saved, "liked", liked);
    }

    private String normalizeRoom(String room) {
        if (room == null || room.isBlank()) return null;
        return room.trim().toUpperCase().replace(" ", "_");
    }

    private String normalizeStyle(String style) {
        if (style == null || style.isBlank()) return null;
        return style.trim().toUpperCase();
    }
}
