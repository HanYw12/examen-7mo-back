package com.hansolutions.ms_ia_validacion.infraestructura.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateJPA;

public interface CandidateRepository extends JpaRepository<CandidateJPA, Long> {
    Optional<CandidateJPA> findByUsername(String username);
}