package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentAnalysisResponse {

        private PersonalData personal_data;

        private ProfessionalProfile professional_profile;

        private List<Experience> experience;

        private List<Education> education;

        private Skills skills;

        private List<Certification> certifications;

        private List<Project> projects;

        private Validation validation;
}