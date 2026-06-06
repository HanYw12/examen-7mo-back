package com.hansolutions.ms_ia_validacion.infraestructura.jpa;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ============================================================
 * EXPERIENCIA LABORAL
 * ============================================================
 *
 * Guarda experiencias separadas
 * para filtros y búsquedas.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "candidate_experiences")
@Builder
public class CandidateExperienceJPA extends AuditableJPA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Relación candidato
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id")
    @JsonBackReference
    private CandidateJPA candidate;

    /**
     * Empresa
     */
    private String company;

    /**
     * Cargo
     */
    private String position;

    /**
     * Fecha inicio
     */
    private LocalDate startDate;

    /**
     * Fecha fin
     */
    private LocalDate endDate;

    /**
     * Duración meses
     */
    private Integer durationMonths;

    /**
     * Tipo empleo:
     * FULL_TIME
     * PART_TIME
     * FREELANCE
     * CONTRACTOR
     */
    private String employmentType;

    private String description;

    private String duration;

    /**
     * Responsabilidades
     */
    @Column(columnDefinition = "TEXT")
    private String responsibilities;

    /**
     * Logros
     */
    @Column(columnDefinition = "TEXT")
    private String achievements;

}