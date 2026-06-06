package com.hansolutions.ms_ia_validacion.infraestructura.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.ApplicationJPA;

@Repository
public interface ApplicationRepository extends JpaRepository<ApplicationJPA, Long> {

    List<ApplicationJPA> findByCandidateId(Long candidateId);

    List<ApplicationJPA> findByJobRoleId(Long jobRoleId);

    boolean existsByCandidateIdAndJobRoleId(Long candidateId, Long jobRoleId);

}