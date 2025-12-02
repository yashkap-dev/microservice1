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
public class ResearchParticipantDTO {
    
    private Long id;
    
    @NotNull(message = "Program ID is required")
    private Long programId;
    
    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name cannot exceed 100 characters")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name cannot exceed 100 characters")
    private String lastName;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    private String email;
    
    @Size(max = 20, message = "Phone number cannot exceed 20 characters")
    private String phoneNumber;
    
    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
    
    @NotNull(message = "Enrollment date is required")
    private LocalDate enrollmentDate;
    
    @Size(max = 10, message = "Gender cannot exceed 10 characters")
    private String gender;
    
    @Size(max = 500, message = "Medical history cannot exceed 500 characters")
    private String medicalHistory;
    
    @NotBlank(message = "Consent status is required")
    @Pattern(regexp = "GIVEN|WITHDRAWN|PENDING", message = "Consent status must be GIVEN, WITHDRAWN, or PENDING")
    private String consentStatus;
    
    private LocalDate consentDate;
    
    @NotNull(message = "Participant number is required")
    @Positive(message = "Participant number must be positive")
    private Integer participantNumber;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

