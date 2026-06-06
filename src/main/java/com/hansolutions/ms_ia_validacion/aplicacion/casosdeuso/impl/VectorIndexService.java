package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.entradas.IEmbeddingService;
import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.entradas.IQdrantService;
import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.entradas.IVectorIndexService;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleRequiredSkillJPA;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.DocumentAnalysisResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VectorIndexService implements IVectorIndexService {

        private final IEmbeddingService embeddingService;
        private final IQdrantService qdrantService;

        private static final String CANDIDATE_COLLECTION = "candidate_vectors";
        private static final String JOB_ROLE_COLLECTION = "jobrolevector";

        public void indexCandidate(Long candidateId, DocumentAnalysisResponse cv) {

                qdrantService.createCollectionIfNotExists(CANDIDATE_COLLECTION);

                List<String> hardSkills = cv.getSkills().getTechnical();

                for (String skill : hardSkills) {

                        String skillText = """
                                        Skill técnico: %s
                                        Perfil: %s
                                        Seniority: %s
                                        Experiencia total: %s años
                                        Herramientas: %s
                                        Experiencia laboral: %s
                                        Proyectos: %s
                                        """.formatted(
                                        skill,
                                        cv.getProfessional_profile().getDeclared_role(),
                                        cv.getProfessional_profile().getSeniority(),
                                        cv.getValidation().getCalculated_total_experience_years(),
                                        cv.getSkills().getTools(),
                                        cv.getExperience(),
                                        cv.getProjects());

                        List<Double> skillVector = embeddingService.generateEmbedding(skillText);

                        String pointId = candidateId + "_skill_" + normalizeSkill(skill);

                        Map<String, Object> payload = Map.of(
                                        "type", "candidate_skill",
                                        "candidateId", candidateId,
                                        "name", cv.getPersonal_data().getName(),
                                        "email", cv.getPersonal_data().getEmail(),
                                        "skill", skill,
                                        "experienceYears", cv.getValidation().getCalculated_total_experience_years(),
                                        "seniority", cv.getProfessional_profile().getSeniority(),
                                        "profile", cv.getProfessional_profile().getDeclared_role());

                        qdrantService.saveVector(
                                        CANDIDATE_COLLECTION,
                                        pointId,
                                        skillVector,
                                        payload);
                }
        }

        private String normalizeSkill(String skill) {
                return skill.toLowerCase()
                                .replaceAll("[^a-z0-9]+", "_")
                                .replaceAll("^_|_$", "");
        }

        public void indexJobRole(Long jobRoleId, JobRoleJPA role) {

                qdrantService.createCollectionIfNotExists(JOB_ROLE_COLLECTION);

                // 1. Vector general del cargo
                String generalText = """
                                Cargo: %s
                                Seniority: %s
                                Experiencia mínima: %s años
                                Descripción: %s
                                Skills requeridas: %s
                                Skills opcionales: %s
                                """.formatted(
                                role.getTitle(),
                                role.getSeniority(),
                                role.getMinExperienceYears(),
                                role.getDescription(),
                                role.getRequiredSkills(),
                                role.getOptionalSkills());

                List<Double> generalVector = embeddingService.generateEmbedding(generalText);

                Map<String, Object> generalPayload = Map.of(
                                "type", "job_role",
                                "jobRoleId", jobRoleId,
                                "title", role.getTitle(),
                                "seniority", role.getSeniority(),
                                "minExperienceYears", role.getMinExperienceYears(),
                                "requiredSkills", role.getRequiredSkills(),
                                "optionalSkills", role.getOptionalSkills());

                qdrantService.saveVector(
                                JOB_ROLE_COLLECTION,
                                "job:%s".formatted(jobRoleId),
                                generalVector,
                                generalPayload);

                // 2. Vectores por skills requeridas
                indexJobRoleSkills(
                                jobRoleId,
                                role,
                                role.getRequiredSkills(),
                                "required");

        }

        private void indexJobRoleSkills(
                        Long jobRoleId,
                        JobRoleJPA role,
                        List<JobRoleRequiredSkillJPA> skills,
                        String skillType) {
                if (skills == null || skills.isEmpty()) {
                        return;
                }

                for (JobRoleRequiredSkillJPA skillEntity : skills) {

                        String skill = skillEntity.getSkill();

                        if (skill == null || skill.isBlank()) {
                                continue;
                        }

                        String skillText = """
                                        Skill requerida para cargo: %s
                                        Skill: %s
                                        Tipo de skill: %s
                                        Seniority: %s
                                        Experiencia mínima: %s años
                                        Descripción del cargo: %s
                                        """.formatted(
                                        role.getTitle(),
                                        skill,
                                        skillType,
                                        role.getSeniority(),
                                        role.getMinExperienceYears(),
                                        role.getDescription());

                        List<Double> skillVector = embeddingService.generateEmbedding(skillText);

                        String pointId = UUID.randomUUID().toString();

                        Map<String, Object> payload = Map.of(
                                        "type", "job_role_skill",
                                        "jobRoleId", jobRoleId,
                                        "skillId", skillEntity.getId(),
                                        "title", role.getTitle(),
                                        "skill", skill,
                                        "skillType", skillType,
                                        "seniority", role.getSeniority(),
                                        "minExperienceYears", role.getMinExperienceYears());

                        qdrantService.saveVector(
                                        JOB_ROLE_COLLECTION,
                                        pointId,
                                        skillVector,
                                        payload);

                        skillEntity.setQdrantPointId(pointId);
                }
        }
}