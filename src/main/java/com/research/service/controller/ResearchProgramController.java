package com.research.service.controller;

import com.research.service.dto.ResearchProgramDTO;
import com.research.service.model.ResearchProgram;
import com.research.service.service.ResearchProgramService;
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
@RequestMapping("/api/v1/programs")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
public class ResearchProgramController {
    
    private final ResearchProgramService programService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<ResearchProgramDTO>> getAllPrograms() {
        log.info("Fetching all research programs");
        return ResponseEntity.ok(programService.getAllProgramsDTO());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ResearchProgramDTO> getProgramById(@PathVariable Long id) {
        log.info("Fetching research program with id: {}", id);
        return ResponseEntity.ok(programService.getProgramDTOById(id));
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResearchProgramDTO> createProgram(
            @Valid @RequestBody ResearchProgramDTO programDTO,
            Authentication authentication) {
        log.info("Creating new research program: {}", programDTO.getProgramName());
        String username = authentication.getName();
        ResearchProgramDTO program = programService.createProgram(programDTO, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(program);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ResearchProgramDTO> updateProgram(
            @PathVariable Long id,
            @Valid @RequestBody ResearchProgramDTO programDTO,
            Authentication authentication) {
        log.info("Updating research program with id: {}", id);
        String username = authentication.getName();
        return ResponseEntity.ok(programService.updateProgram(id, programDTO, username));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProgram(
            @PathVariable Long id,
            Authentication authentication) {
        log.info("Deleting research program with id: {}", id);
        String username = authentication.getName();
        programService.deleteProgram(id, username);
        return ResponseEntity.noContent().build();
    }
}

