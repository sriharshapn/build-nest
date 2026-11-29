package com.homebuild.backend.repository;

import com.homebuild.backend.entity.ProfessionalProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfessionalProjectRepository extends JpaRepository<ProfessionalProject, Long> {
}
