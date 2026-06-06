package com.hansolutions.ms_ia_validacion.infraestructura.repositorios;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleRequiredSkillJPA;

public interface JobRoleRequiredSkillRepository extends JpaRepository<JobRoleRequiredSkillJPA, Long> {
    @Query("""
                SELECT s
                FROM JobRoleRequiredSkillJPA s
                WHERE LOWER(s.skill) LIKE LOWER(CONCAT('%', :query, '%'))
            """)
    Page<JobRoleRequiredSkillJPA> searchBySkill(
            @Param("query") String query,
            Pageable pageable);

    List<JobRoleRequiredSkillJPA> findBySkillIgnoreCase(String skill);
}
