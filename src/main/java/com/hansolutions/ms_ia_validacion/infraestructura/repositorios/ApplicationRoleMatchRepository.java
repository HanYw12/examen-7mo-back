package com.hansolutions.ms_ia_validacion.infraestructura.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.ApplicationRoleMatchJPA;

@Repository
public interface ApplicationRoleMatchRepository extends JpaRepository<ApplicationRoleMatchJPA, Long> {

    Optional<ApplicationRoleMatchJPA> findByApplicationId(Long applicationId);

}