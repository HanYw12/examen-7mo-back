package com.hansolutions.ms_ia_validacion.infraestructura.jpa;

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
 * SKILLS CANDIDATO
 * ============================================================
 *
 * Guarda skills normalizadas.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "candidate_skills")
@Builder
public class CandidateSkillJPA extends AuditableJPA {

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
     * Nombre skill
     */
    private String skill;

    /**
     * Tipo:
     * technical
     * soft
     * tool
     * language
     */
    private String skillType;

    @Column(name = "qdrant_point_id")
    private String qdrantPointId;
}