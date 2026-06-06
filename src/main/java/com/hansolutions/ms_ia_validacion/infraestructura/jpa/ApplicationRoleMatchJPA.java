package com.hansolutions.ms_ia_validacion.infraestructura.jpa;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "application_role_matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationRoleMatchJPA extends AuditableJPA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Aplicación evaluada.
     */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false, unique = true, foreignKey = @ForeignKey(name = "fk_role_match_application"))
    private ApplicationJPA application;

    @Column(name = "final_score", precision = 5, scale = 2)
    private BigDecimal finalScore;

    @Column(name = "skills_score", precision = 5, scale = 2)
    private BigDecimal skillsScore;

    @Column(name = "experience_score", precision = 5, scale = 2)
    private BigDecimal experienceScore;

    @Column(name = "seniority_score", precision = 5, scale = 2)
    private BigDecimal seniorityScore;

    @Column(name = "grant_score", precision = 5, scale = 2)
    private BigDecimal grantScore;

    @Column(name = "consistency_score", precision = 5, scale = 2)
    private BigDecimal consistencyScore;

    /**
     * Skills encontradas en común.
     */
    @Column(name = "matched_skills", columnDefinition = "TEXT")
    private String matchedSkills;

    /**
     * Skills requeridas pero no encontradas.
     */
    @Column(name = "missing_skills", columnDefinition = "TEXT")
    private String missingSkills;

    /**
     * Riesgos detectados durante el análisis.
     */
    @Column(name = "risks", columnDefinition = "TEXT")
    private String risks;

    /**
     * Recomendación final generada por IA.
     */
    @Column(name = "recommendation", columnDefinition = "TEXT")
    private String recommendation;
}