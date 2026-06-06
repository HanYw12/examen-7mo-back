package com.hansolutions.ms_ia_validacion.infraestructura.repositorios;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateCvAnalysisJPA;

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

public interface CandidateCvAnalysisRepository extends JpaRepository<CandidateCvAnalysisJPA, Long> {

}