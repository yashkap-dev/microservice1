package com.research.service.controller;

import com.research.service.dto.ResearchParticipantDTO;
import com.research.service.model.ResearchParticipant;
import com.research.service.service.ResearchParticipantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/participants")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class ResearchParticipantController {
    
    private final ResearchParticipantService participantService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<ResearchParticipantDTO>> getAllParticipants() {
        log.info("Fetching all research participants");
        return ResponseEntity.ok(participantService.getAllParticipantsDTO());
    }
    
    @GetMapping("/program/{programId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<ResearchParticipantDTO>> getParticipantsByProgram(@PathVariable Long programId) {
        log.info("Fetching participants for program id: {}", programId);
        return ResponseEntity.ok(participantService.getParticipantsByProgramIdDTO(programId));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ResearchParticipantDTO> getParticipantById(@PathVariable Long id) {
        log.info("Fetching research participant with id: {}", id);
        return ResponseEntity.ok(participantService.getParticipantDTOById(id));
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResearchParticipantDTO> createParticipant(
            @Valid @RequestBody ResearchParticipantDTO participantDTO,
            Authentication authentication) {
        log.info("Creating new research participant: {} {}", 
                participantDTO.getFirstName(), participantDTO.getLastName());
        String username = authentication.getName();
        ResearchParticipantDTO participant = participantService.createParticipant(participantDTO, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(participant);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResearchParticipantDTO> updateParticipant(
            @PathVariable Long id,
            @Valid @RequestBody ResearchParticipantDTO participantDTO,
            Authentication authentication) {
        log.info("Updating research participant with id: {}", id);
        String username = authentication.getName();
        return ResponseEntity.ok(participantService.updateParticipant(id, participantDTO, username));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteParticipant(
            @PathVariable Long id,
            Authentication authentication) {
        log.info("Deleting research participant with id: {}", id);
        String username = authentication.getName();
        participantService.deleteParticipant(id, username);
        return ResponseEntity.noContent().build();
    }
}

