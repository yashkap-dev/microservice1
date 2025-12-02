package com.research.service.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "research_programs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResearchProgram {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 255)
    private String programName;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false)
    private LocalDate startDate;
    
    @Column(nullable = false)
    private LocalDate endDate;
    
    @Column(nullable = false)
    private Double budget;
    
    @Column(length = 100)
    private String principalInvestigator;
    
    @Column(length = 50)
    private String status; // ACTIVE, COMPLETED, SUSPENDED
    
    @Column(nullable = false)
    private Integer targetParticipants;
    
    @OneToMany(mappedBy = "researchProgram", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResearchParticipant> participants = new ArrayList<>();
    
    @OneToMany(mappedBy = "researchProgram", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FileAttachment> attachments = new ArrayList<>();
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(nullable = false)
    private String createdBy;
    
    @Column(nullable = false)
    private String lastModifiedBy;
}

