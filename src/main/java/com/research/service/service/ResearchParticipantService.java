package com.research.service.service;

import com.research.service.dto.ResearchParticipantDTO;
import com.research.service.exception.ResourceNotFoundException;
import com.research.service.model.ResearchParticipant;
import com.research.service.model.ResearchProgram;
import com.research.service.repository.ResearchParticipantRepository;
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
public class ResearchParticipantService {
    
    private final ResearchParticipantRepository participantRepository;
    private final ResearchProgramRepository programRepository;
    private final MessagePublisherService messagePublisher;
    
    public List<ResearchParticipant> getAllParticipants() {
        return participantRepository.findAll();
    }
    
    public List<ResearchParticipant> getParticipantsByProgramId(Long programId) {
        return participantRepository.findByResearchProgramId(programId);
    }
    
    public ResearchParticipant getParticipantById(Long id) {
        return participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found with id: " + id));
    }
    
    @Transactional
    public ResearchParticipantDTO createParticipant(ResearchParticipantDTO dto, String username) {
        ResearchProgram program = programRepository.findById(dto.getProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program not found with id: " + dto.getProgramId()));
        
        ResearchParticipant participant = ResearchParticipant.builder()
                .researchProgram(program)
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .dateOfBirth(dto.getDateOfBirth())
                .enrollmentDate(dto.getEnrollmentDate())
                .gender(dto.getGender())
                .medicalHistory(dto.getMedicalHistory())
                .consentStatus(dto.getConsentStatus())
                .consentDate(dto.getConsentDate())
                .participantNumber(dto.getParticipantNumber())
                .createdBy(username)
                .lastModifiedBy(username)
                .build();
        
        ResearchParticipant savedParticipant = participantRepository.save(participant);
        log.info("Research participant created successfully with id: {}", savedParticipant.getId());
        return convertToDTO(savedParticipant);
    }
    
    @Transactional
    public ResearchParticipantDTO updateParticipant(Long id, ResearchParticipantDTO dto, String username) {
        ResearchParticipant participant = getParticipantById(id);
        
        if (!participant.getResearchProgram().getId().equals(dto.getProgramId())) {
            ResearchProgram program = programRepository.findById(dto.getProgramId())
                    .orElseThrow(() -> new ResourceNotFoundException("Program not found with id: " + dto.getProgramId()));
            participant.setResearchProgram(program);
        }
        
        participant.setFirstName(dto.getFirstName());
        participant.setLastName(dto.getLastName());
        participant.setEmail(dto.getEmail());
        participant.setPhoneNumber(dto.getPhoneNumber());
        participant.setDateOfBirth(dto.getDateOfBirth());
        participant.setEnrollmentDate(dto.getEnrollmentDate());
        participant.setGender(dto.getGender());
        participant.setMedicalHistory(dto.getMedicalHistory());
        participant.setConsentStatus(dto.getConsentStatus());
        participant.setConsentDate(dto.getConsentDate());
        participant.setParticipantNumber(dto.getParticipantNumber());
        participant.setLastModifiedBy(username);
        
        ResearchParticipant updatedParticipant = participantRepository.save(participant);
        log.info("Research participant updated successfully with id: {}", id);
        return convertToDTO(updatedParticipant);
    }
    
    @Transactional
    public void deleteParticipant(Long id, String username) {
        ResearchParticipant participant = getParticipantById(id);
        
        // Create a serializable representation of the participant
        Map<String, Object> participantData = new HashMap<>();
        participantData.put("id", participant.getId());
        participantData.put("firstName", participant.getFirstName());
        participantData.put("lastName", participant.getLastName());
        participantData.put("email", participant.getEmail());
        participantData.put("phoneNumber", participant.getPhoneNumber());
        participantData.put("dateOfBirth", participant.getDateOfBirth() != null ? participant.getDateOfBirth().toString() : null);
        participantData.put("enrollmentDate", participant.getEnrollmentDate() != null ? participant.getEnrollmentDate().toString() : null);
        participantData.put("gender", participant.getGender());
        participantData.put("medicalHistory", participant.getMedicalHistory());
        participantData.put("consentStatus", participant.getConsentStatus() != null ? participant.getConsentStatus().toString() : null);
        participantData.put("consentDate", participant.getConsentDate() != null ? participant.getConsentDate().toString() : null);
        participantData.put("participantNumber", participant.getParticipantNumber());
        participantData.put("programId", participant.getResearchProgram() != null ? participant.getResearchProgram().getId() : null);
        participantData.put("programName", participant.getResearchProgram() != null ? participant.getResearchProgram().getProgramName() : null);
        participantData.put("createdBy", participant.getCreatedBy());
        participantData.put("createdAt", participant.getCreatedAt() != null ? participant.getCreatedAt().toString() : null);
        participantData.put("lastModifiedBy", participant.getLastModifiedBy());
        participantData.put("updatedAt", participant.getUpdatedAt() != null ? participant.getUpdatedAt().toString() : null);
        
        // Prepare audit message
        Map<String, Object> auditData = new HashMap<>();
        auditData.put("entityType", "RESEARCH_PARTICIPANT");
        auditData.put("entityId", id);
        auditData.put("entityName", participant.getFirstName() + " " + participant.getLastName());
        auditData.put("deletedBy", username);
        auditData.put("deletedAt", LocalDateTime.now().toString());
        auditData.put("data", participantData);
        
        // Send message to audit service
        messagePublisher.publishDeleteAudit(auditData);
        
        // Delete the participant
        participantRepository.delete(participant);
        log.info("Research participant deleted successfully with id: {}", id);
    }
    
    // DTO Mapper methods
    public List<ResearchParticipantDTO> getAllParticipantsDTO() {
        return participantRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }
    
    public List<ResearchParticipantDTO> getParticipantsByProgramIdDTO(Long programId) {
        return participantRepository.findByResearchProgramId(programId).stream()
                .map(this::convertToDTO)
                .toList();
    }
    
    public ResearchParticipantDTO getParticipantDTOById(Long id) {
        ResearchParticipant participant = participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found with id: " + id));
        return convertToDTO(participant);
    }
    
    private ResearchParticipantDTO convertToDTO(ResearchParticipant participant) {
        return ResearchParticipantDTO.builder()
                .id(participant.getId())
                .programId(participant.getResearchProgram() != null ? participant.getResearchProgram().getId() : null)
                .firstName(participant.getFirstName())
                .lastName(participant.getLastName())
                .email(participant.getEmail())
                .phoneNumber(participant.getPhoneNumber())
                .dateOfBirth(participant.getDateOfBirth())
                .gender(participant.getGender())
                .enrollmentDate(participant.getEnrollmentDate())
                .medicalHistory(participant.getMedicalHistory())
                .consentStatus(participant.getConsentStatus())
                .consentDate(participant.getConsentDate())
                .participantNumber(participant.getParticipantNumber())
                .createdAt(participant.getCreatedAt())
                .updatedAt(participant.getUpdatedAt())
                .build();
    }
}

