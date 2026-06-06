package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.entradas.ISkillService;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleRequiredSkillJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.repositorios.JobRoleRequiredSkillRepository;

@Service
public class SkillService implements ISkillService {

    @Autowired
    private JobRoleRequiredSkillRepository jobRoleRequiredSkillRepository;

    @Override
    public Page<JobRoleRequiredSkillJPA> findSkills(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return jobRoleRequiredSkillRepository.findAll(pageable);
        }

        return jobRoleRequiredSkillRepository.searchBySkill(query, pageable);
    }

}
