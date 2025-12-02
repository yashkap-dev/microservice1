package com.research.service.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResearchProgramDTO {
    
    private Long id;
    
    @NotBlank(message = "Program name is required")
    @Size(max = 255, message = "Program name cannot exceed 255 characters")
    private String programName;
    
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
    
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    
    @NotNull(message = "End date is required")
    private LocalDate endDate;
    
    @NotNull(message = "Budget is required")
    @Positive(message = "Budget must be positive")
    private Double budget;
    
    @Size(max = 100, message = "Principal investigator name cannot exceed 100 characters")
    private String principalInvestigator;
    
    @NotBlank(message = "Status is required")
    @Pattern(regexp = "ACTIVE|COMPLETED|SUSPENDED", message = "Status must be ACTIVE, COMPLETED, or SUSPENDED")
    private String status;
    
    @NotNull(message = "Target participants is required")
    @Positive(message = "Target participants must be positive")
    private Integer targetParticipants;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String lastModifiedBy;
}

