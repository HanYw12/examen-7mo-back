package com.hansolutions.ms_ia_validacion.infraestructura.jpa;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ============================================================
 * CARGOS / PUESTOS
 * ============================================================
 *
 * Define puestos disponibles.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "job_roles")
public class JobRoleJPA extends AuditableJPA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre cargo
     */
    private String title;

    /**
     * Nombre del area
     */
    private String area;

    /**
     * Cantidad de Vacantes
     */
    private Long vacantes;

    /**
     * Seniority esperado
     */
    private String seniority;

    /**
     * Descripción cargo
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Experiencia mínima
     */
    private Double minExperienceYears;

    /**
     * Experiencia máxima
     */
    private Double maxExperienceYears;

    /**
     * Estado:
     * ACTIVE
     * CLOSED
     * DRAFT
     */
    private String status;

    /**
     * Referencia vector Qdrant
     */
    private String qdrantPointId;

    /**
     * Fecha creación
     */
    private LocalDateTime createdAt;

    /**
     * Skills obligatorias
     */
    @OneToMany(mappedBy = "jobRole", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<JobRoleRequiredSkillJPA> requiredSkills = new ArrayList<>();

    /**
     * Skills opcionales
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "job_role_optional_skills", joinColumns = @JoinColumn(name = "job_role_id"))
    @Column(name = "skill")
    private List<String> optionalSkills;

    /**
     * Responsabilidades
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "job_role_responsibilities", joinColumns = @JoinColumn(name = "job_role_id"))
    @Column(name = "responsibility")
    private List<String> responsibilities;
}