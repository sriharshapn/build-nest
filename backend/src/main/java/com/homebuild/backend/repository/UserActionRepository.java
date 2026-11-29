package com.homebuild.backend.repository;

import com.homebuild.backend.entity.UserAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserActionRepository extends JpaRepository<UserAction, Long> {
    List<UserAction> findByUserId(Long userId);
    List<UserAction> findByUserIdAndKind(Long userId, String kind);
    Optional<UserAction> findByUserIdAndDesignIdAndKind(Long userId, Long designId, String kind);
}
