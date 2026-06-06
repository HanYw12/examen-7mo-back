package com.hansolutions.ms_ia_validacion.infraestructura.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateRoleMatchJPA;

/**
 * ============================================================
 * MATCH CANDIDATO VS CARGO
 * ============================================================
 *
 * Resultado comparación.
 */

public interface CandidateRoleMatchRepository extends JpaRepository<CandidateRoleMatchJPA, Long> {
}