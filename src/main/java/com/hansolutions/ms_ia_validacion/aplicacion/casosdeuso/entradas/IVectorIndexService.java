package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.entradas;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleJPA;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.DocumentAnalysisResponse;

public interface IVectorIndexService {
    void indexCandidate(Long candidateId, DocumentAnalysisResponse cv);

    void indexJobRole(Long jobRoleId, JobRoleJPA role);
}
