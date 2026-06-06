package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.entradas;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleRequiredSkillJPA;

public interface ISkillService {
    Page<JobRoleRequiredSkillJPA> findSkills(String query, Pageable pageable);
}
