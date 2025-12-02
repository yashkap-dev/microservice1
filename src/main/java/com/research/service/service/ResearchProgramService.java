package com.research.service.service;

import com.research.service.dto.ResearchProgramDTO;
import com.research.service.exception.ResourceNotFoundException;
import com.research.service.model.ResearchProgram;
import com.research.service.repository.ResearchProgramRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResearchProgramService {
    
    private final ResearchProgramRepository programRepository;
    private final MessagePublisherService messagePublisher;
    
    public List<ResearchProgram> getAllPrograms() {
        return programRepository.findAll();
    }
    
    public ResearchProgram getProgramById(Long id) {
        return programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program not found with id: " + id));
    }
    
    @Transactional
    public ResearchProgramDTO createProgram(ResearchProgramDTO dto, String username) {
        ResearchProgram program = ResearchProgram.builder()
                .programName(dto.getProgramName())
                .description(dto.getDescription())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .budget(dto.getBudget())
                .principalInvestigator(dto.getPrincipalInvestigator())
                .status(dto.getStatus())
                .targetParticipants(dto.getTargetParticipants())
                .createdBy(username)
                .lastModifiedBy(username)
                .build();
        
        ResearchProgram savedProgram = programRepository.save(program);
        log.info("Research program created successfully with id: {}", savedProgram.getId());
        return convertToDTO(savedProgram);
    }
    
    @Transactional
    public ResearchProgramDTO updateProgram(Long id, ResearchProgramDTO dto, String username) {
        ResearchProgram program = getProgramById(id);
        
        program.setProgramName(dto.getProgramName());
        program.setDescription(dto.getDescription());
        program.setStartDate(dto.getStartDate());
        program.setEndDate(dto.getEndDate());
        program.setBudget(dto.getBudget());
        program.setPrincipalInvestigator(dto.getPrincipalInvestigator());
        program.setStatus(dto.getStatus());
        program.setTargetParticipants(dto.getTargetParticipants());
        program.setLastModifiedBy(username);
        
        ResearchProgram updatedProgram = programRepository.save(program);
        log.info("Research program updated successfully with id: {}", id);
        return convertToDTO(updatedProgram);
    }
    
    @Transactional
    public void deleteProgram(Long id, String username) {
        ResearchProgram program = getProgramById(id);
        
        // Create a serializable representation of the program
        Map<String, Object> programData = new HashMap<>();
        programData.put("id", program.getId());
        programData.put("programName", program.getProgramName());
        programData.put("description", program.getDescription());
        programData.put("startDate", program.getStartDate() != null ? program.getStartDate().toString() : null);
        programData.put("endDate", program.getEndDate() != null ? program.getEndDate().toString() : null);
        programData.put("budget", program.getBudget());
        programData.put("principalInvestigator", program.getPrincipalInvestigator());
        programData.put("status", program.getStatus() != null ? program.getStatus().toString() : null);
        programData.put("targetParticipants", program.getTargetParticipants());
        programData.put("createdBy", program.getCreatedBy());
        programData.put("createdAt", program.getCreatedAt() != null ? program.getCreatedAt().toString() : null);
        programData.put("lastModifiedBy", program.getLastModifiedBy());
        programData.put("updatedAt", program.getUpdatedAt() != null ? program.getUpdatedAt().toString() : null);
        
        // Prepare audit message
        Map<String, Object> auditData = new HashMap<>();
        auditData.put("entityType", "RESEARCH_PROGRAM");
        auditData.put("entityId", id);
        auditData.put("entityName", program.getProgramName());
        auditData.put("deletedBy", username);
        auditData.put("deletedAt", LocalDateTime.now().toString());
        auditData.put("data", programData);
        
        // Send message to audit service
        messagePublisher.publishDeleteAudit(auditData);
        
        // Delete the program
        programRepository.delete(program);
        log.info("Research program deleted successfully with id: {}", id);
    }
    
    // DTO Mapper methods
    public List<ResearchProgramDTO> getAllProgramsDTO() {
        return programRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }
    
    public ResearchProgramDTO getProgramDTOById(Long id) {
        ResearchProgram program = programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Program not found with id: " + id));
        return convertToDTO(program);
    }
    
    private ResearchProgramDTO convertToDTO(ResearchProgram program) {
        return ResearchProgramDTO.builder()
                .id(program.getId())
                .programName(program.getProgramName())
                .description(program.getDescription())
                .startDate(program.getStartDate())
                .endDate(program.getEndDate())
                .budget(program.getBudget())
                .principalInvestigator(program.getPrincipalInvestigator())
                .status(program.getStatus())
                .targetParticipants(program.getTargetParticipants())
                .createdAt(program.getCreatedAt())
                .updatedAt(program.getUpdatedAt())
                .createdBy(program.getCreatedBy())
                .lastModifiedBy(program.getLastModifiedBy())
                .build();
    }
}

