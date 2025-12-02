package com.research.service.repository;

import com.research.service.model.ResearchProgram;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResearchProgramRepository extends JpaRepository<ResearchProgram, Long> {
}

