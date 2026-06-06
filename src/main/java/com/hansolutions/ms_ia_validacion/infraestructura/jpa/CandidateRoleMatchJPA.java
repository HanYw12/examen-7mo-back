package com.hansolutions.ms_ia_validacion.infraestructura.jpa;

import java.time.LocalDateTime;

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
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ============================================================
 * MATCH CANDIDATO VS CARGO
 * ============================================================
 *
 * Resultado comparación.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "candidate_role_matches")
public class CandidateRoleMatchJPA extends AuditableJPA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Candidato
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id")
    private CandidateJPA candidate;

    /**
     * Cargo comparado
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_role_id")
    private JobRoleJPA jobRole;

    /**
     * Score semántico Qdrant
     */
    private Double qdrantScore;

    /**
     * Match skills exactas
     */
    private Double skillsScore;

    /**
     * Match experiencia
     */
    private Double experienceScore;

    /**
     * Match seniority
     */
    private Double seniorityScore;

    /**
     * Score consistencia CV
     */
    private Double consistencyScore;

    /**
     * Score final total
     */
    private Double finalScore;

    /**
     * Skills encontradas
     */
    @Column(columnDefinition = "TEXT")
    private String matchedSkills;

    /**
     * Skills faltantes
     */
    @Column(columnDefinition = "TEXT")
    private String missingSkills;

    /**
     * Riesgos detectados
     */
    @Column(columnDefinition = "TEXT")
    private String risks;

    /**
     * Recomendación IA
     */
    @Column(columnDefinition = "TEXT")
    private String recommendation;

    /**
     * Fecha comparación
     */
    private LocalDateTime createdAt;
}