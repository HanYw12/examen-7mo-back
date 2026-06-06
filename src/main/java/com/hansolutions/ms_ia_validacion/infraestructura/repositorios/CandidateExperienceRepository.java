package com.hansolutions.ms_ia_validacion.infraestructura.repositorios;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateCvAnalysisJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateExperienceJPA;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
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
 * EXPERIENCIA LABORAL
 * ============================================================
 *
 * Guarda experiencias separadas
 * para filtros y búsquedas.
 */

public interface CandidateExperienceRepository extends JpaRepository<CandidateExperienceJPA, Long> {
}