package com.hansolutions.ms_ia_validacion.infraestructura.jpa;

import java.time.LocalDateTime;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationJPA extends AuditableJPA {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Candidato que realiza la postulación.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id", nullable = false, foreignKey = @ForeignKey(name = "fk_application_candidate"))
    private CandidateJPA candidate;

    /**
     * Vacante a la que aplica el candidato.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_role_id", nullable = false, foreignKey = @ForeignKey(name = "fk_application_job_role"))
    private JobRoleJPA jobRole;

    /**
     * Estado de la aplicación.
     * APPLIED, IN_REVIEW, INTERVIEW, REJECTED, HIRED...
     */
    @Column(name = "status", nullable = false, length = 50)
    private String status;

    /**
     * Fecha de postulación.
     */
    @Column(name = "applied_at", nullable = false)
    private LocalDateTime appliedAt;

    /**
     * Resultado del match para esta aplicación.
     */
    @OneToOne(mappedBy = "application", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private ApplicationRoleMatchJPA roleMatch;
}