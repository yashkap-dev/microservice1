package com.research.service.repository;

import com.research.service.model.ResearchParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResearchParticipantRepository extends JpaRepository<ResearchParticipant, Long> {
    List<ResearchParticipant> findByResearchProgramId(Long programId);
}

