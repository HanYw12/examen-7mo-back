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
 * ANALISIS IA DEL CURRICULUM
 * ============================================================
 *
 * Guarda:
 * - texto original
 * - JSON generado por IA
 * - métricas generales
 * - referencia vector Qdrant
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "candidate_cv_analysis")
public class CandidateCvAnalysisJPA extends AuditableJPA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Relación candidato
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id")
    private CandidateJPA candidate;

    /**
     * Texto extraído por Tika
     */
    @Column(columnDefinition = "TEXT")
    private String rawCvText;

    /**
     * JSON completo generado por IA
     */
    @Column(columnDefinition = "TEXT")
    private String analysisJson;

    /**
     * Cargo detectado por IA
     */
    private String declaredRole;

    /**
     * Seniority detectado
     */
    private String seniority;

    /**
     * Especialidad principal
     */
    private String mainSpecialty;

    /**
     * Experiencia calculada
     */
    private Double calculatedExperienceYears;

    /**
     * Score consistencia CV
     */
    private Integer consistencyScore;

    /**
     * ID vector en Qdrant
     */
    private String qdrantPointId;

    /**
     * Fecha análisis
     */
    private LocalDateTime createdAt;
}