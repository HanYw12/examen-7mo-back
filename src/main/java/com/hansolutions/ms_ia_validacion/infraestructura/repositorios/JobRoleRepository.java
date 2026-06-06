package com.hansolutions.ms_ia_validacion.infraestructura.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleJPA;

/**
 * ============================================================
 * CARGOS / PUESTOS
 * ============================================================
 *
 * Define puestos disponibles.
 */

public interface JobRoleRepository extends JpaRepository<JobRoleJPA, Long> {
    List<JobRoleJPA> findByStatus(String status);

    List<JobRoleJPA> findAllByUsuarioCreacion(String user);
}