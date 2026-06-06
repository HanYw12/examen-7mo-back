package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleRequiredSkillJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.repositorios.JobRoleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JobRoleService {
    @Autowired
    private final JobRoleRepository jobRoleRepository;
    @Autowired
    private final EmbeddingService embeddingService;
    @Autowired
    private final QdrantService qdrantService;

    private static final String JOB_ROLE_COLLECTION = "jobrolevector";

    public JobRoleJPA createRole(JobRoleJPA role) {

        role.setStatus("ACTIVE");
        role.setCreatedAt(LocalDateTime.now());

        if (role.getRequiredSkills() != null) {
            role.getRequiredSkills().forEach(skill -> {
                skill.setJobRole(role);
            });
        }

        JobRoleJPA saved = jobRoleRepository.save(role);

        qdrantService.createCollectionIfNotExists(JOB_ROLE_COLLECTION);

        String text = buildRoleEmbeddingText(saved);

        List<Double> vector = embeddingService.generateEmbedding(text);

        String rolePointId = UUID.randomUUID().toString();

        Map<String, Object> payload = Map.of(
                "type", "job_role",
                "jobRoleId", saved.getId(),
                "title", saved.getTitle(),
                "seniority", saved.getSeniority(),
                "status", saved.getStatus(),
                "minExperienceYears", saved.getMinExperienceYears());

        qdrantService.saveVector(
                JOB_ROLE_COLLECTION,
                rolePointId,
                vector,
                payload);

        saved.setQdrantPointId(rolePointId);

        if (saved.getRequiredSkills() != null) {
            for (JobRoleRequiredSkillJPA skillEntity : saved.getRequiredSkills()) {

                String skill = skillEntity.getSkill();
                String pointId = UUID.randomUUID().toString();

                List<Double> skillVector = embeddingService.generateEmbedding(skill);

                Map<String, Object> payloadSkill = Map.of(
                        "type", "job_role_skill",
                        "jobRoleId", saved.getId(),
                        "skillId", skillEntity.getId(),
                        "skill", skill,
                        "skillType", "required",
                        "title", saved.getTitle());

                qdrantService.saveVector(
                        JOB_ROLE_COLLECTION,
                        pointId,
                        skillVector,
                        payloadSkill);

                skillEntity.setQdrantPointId(pointId);
            }
        }

        return jobRoleRepository.save(saved);
    }

    public JobRoleJPA updateRole(Long id, JobRoleJPA roleRequest) {

        JobRoleJPA existing = jobRoleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job role no encontrado"));

        existing.setTitle(roleRequest.getTitle());
        existing.setArea(roleRequest.getArea());
        existing.setVacantes(roleRequest.getVacantes());
        existing.setSeniority(roleRequest.getSeniority());
        existing.setDescription(roleRequest.getDescription());
        existing.setMinExperienceYears(roleRequest.getMinExperienceYears());
        existing.setMaxExperienceYears(roleRequest.getMaxExperienceYears());
        existing.setOptionalSkills(roleRequest.getOptionalSkills());
        existing.setResponsibilities(roleRequest.getResponsibilities());

        if (roleRequest.getStatus() != null) {
            existing.setStatus(roleRequest.getStatus());
        }

        // Reemplazar requiredSkills
        existing.getRequiredSkills().clear();

        existing.getRequiredSkills().clear();

        if (roleRequest.getRequiredSkills() != null) {
            roleRequest.getRequiredSkills().forEach(skill -> {

                if (skill.getSkill() == null || skill.getSkill().isBlank()) {
                    return;
                }

                JobRoleRequiredSkillJPA newSkill = new JobRoleRequiredSkillJPA();
                newSkill.setSkill(skill.getSkill().trim());
                newSkill.setJobRole(existing);

                existing.getRequiredSkills().add(newSkill);
            });
        }

        JobRoleJPA saved = jobRoleRepository.save(existing);

        qdrantService.createCollectionIfNotExists(JOB_ROLE_COLLECTION);

        String text = buildRoleEmbeddingText(saved);
        List<Double> vector = embeddingService.generateEmbedding(text);

        String rolePointId = saved.getQdrantPointId();

        if (rolePointId == null || rolePointId.isBlank()) {
            rolePointId = UUID.randomUUID().toString();
            saved.setQdrantPointId(rolePointId);
        }

        Map<String, Object> payload = Map.of(
                "type", "job_role",
                "jobRoleId", saved.getId(),
                "title", saved.getTitle(),
                "seniority", saved.getSeniority(),
                "status", saved.getStatus(),
                "minExperienceYears", saved.getMinExperienceYears());

        qdrantService.saveVector(
                JOB_ROLE_COLLECTION,
                rolePointId,
                vector,
                payload);

        if (saved.getRequiredSkills() != null) {
            for (JobRoleRequiredSkillJPA skillEntity : saved.getRequiredSkills()) {

                String skill = skillEntity.getSkill();
                String pointId = skillEntity.getQdrantPointId();

                if (pointId == null || pointId.isBlank()) {
                    pointId = UUID.randomUUID().toString();
                }

                List<Double> skillVector = embeddingService.generateEmbedding(skill);

                Map<String, Object> payloadSkill = Map.of(
                        "type", "job_role_skill",
                        "jobRoleId", saved.getId(),
                        "skillId", skillEntity.getId(),
                        "skill", skill,
                        "skillType", "required",
                        "title", saved.getTitle());

                qdrantService.saveVector(
                        JOB_ROLE_COLLECTION,
                        pointId,
                        skillVector,
                        payloadSkill);

                skillEntity.setQdrantPointId(pointId);
            }
        }

        return jobRoleRepository.save(saved);
    }

    public JobRoleJPA updateStatus(Long id, String status) {

        JobRoleJPA role = jobRoleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job role no encontrado"));

        role.setStatus(status);

        JobRoleJPA saved = jobRoleRepository.save(role);

        if (saved.getQdrantPointId() != null) {
            String text = buildRoleEmbeddingText(saved);
            List<Double> vector = embeddingService.generateEmbedding(text);

            Map<String, Object> payload = Map.of(
                    "type", "job_role",
                    "jobRoleId", saved.getId(),
                    "title", saved.getTitle(),
                    "seniority", saved.getSeniority(),
                    "status", saved.getStatus(),
                    "minExperienceYears", saved.getMinExperienceYears());

            qdrantService.saveVector(
                    JOB_ROLE_COLLECTION,
                    saved.getQdrantPointId(),
                    vector,
                    payload);
        }

        return saved;
    }

    private String normalizeSkill(String skill) {
        return skill.toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_|_$", "");
    }

    public List<JobRoleJPA> findAll() {
        return jobRoleRepository.findAll();
    }

    public List<JobRoleJPA> findAllByUser() {

        return jobRoleRepository.findAllByUsuarioCreacion(obtenerUsuarioActual());
    }

    private String obtenerUsuarioActual() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated())
            return "system";

        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            return jwt.getSubject();
        }
        return auth.getName();// Aquí integrarías Spring Security para obtener el usuario autenticado
    }

    public List<JobRoleJPA> findActiveRoles() {
        return jobRoleRepository.findByStatus("ACTIVE");
    }

    public JobRoleJPA findById(Long id) {
        return jobRoleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("JobRoleJPA not found"));
    }

    public JobRoleJPA closeRole(Long id) {
        JobRoleJPA role = findById(id);
        role.setStatus("CLOSED");
        return jobRoleRepository.save(role);
    }

    private String buildRoleEmbeddingText(JobRoleJPA role) {
        return """
                Cargo: %s
                Seniority: %s
                Experiencia mínima: %s años
                Experiencia máxima: %s años

                Descripción:
                %s

                Responsabilidades:
                %s
                """.formatted(
                role.getTitle(),
                role.getSeniority(),
                role.getMinExperienceYears(),
                role.getMaxExperienceYears(),
                role.getDescription(),
                String.join(", ", role.getResponsibilities()));
    }
}