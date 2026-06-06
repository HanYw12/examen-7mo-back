package com.hansolutions.ms_ia_validacion.infraestructura.repositorios;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateSkillJPA;

/**
 * ============================================================
 * SKILLS CANDIDATO
 * ============================================================
 *
 * Guarda skills normalizadas.
 */

public interface CandidateSkillRepository extends JpaRepository<CandidateSkillJPA, Long> {

    @Query(value = """
            SELECT *
            FROM candidate_skills
            WHERE UPPER(skill) = UPPER(:skill)
            ORDER BY id DESC
            LIMIT 1
            """, nativeQuery = true)
    Optional<CandidateSkillJPA> findBySkillIgnoreCase(@Param("skill") String skill);

}