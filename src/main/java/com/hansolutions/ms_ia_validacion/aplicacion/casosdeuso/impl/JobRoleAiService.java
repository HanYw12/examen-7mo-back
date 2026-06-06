package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleRequiredSkillJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.repositorios.JobRoleRepository;
import com.hansolutions.ms_ia_validacion.infraestructura.repositorios.JobRoleRequiredSkillRepository;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.QdrantSearchResult;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class JobRoleAiService {

    private static final String SKILL_COLLECTION = "jobrolevector";
    private static final double SKILL_MATCH_THRESHOLD = 0.90;

    private final ChatModel chatModel;
    private final ObjectMapper objectMapper;
    private final EmbeddingService embeddingService;
    private final QdrantService qdrantService;
    private final JobRoleRequiredSkillRepository skillRepository;

    public JobRoleJPA generateFromText(String text) {
        try {
            String aiResponse = generateJobRoleJson(text);

            JobRoleJPA jobRole = objectMapper.readValue(
                    aiResponse,
                    JobRoleJPA.class);

            normalizeRequiredSkills(jobRole);

            return jobRole;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Error generando puesto desde IA: " + e.getMessage(),
                    e);
        }
    }

    private String generateJobRoleJson(String text) {

        String prompt = """
                Eres un experto en recursos humanos.

                A partir del siguiente texto, genera un puesto de trabajo en formato JSON válido.

                IMPORTANTE:
                - Responde únicamente JSON válido.
                - No uses markdown.
                - No uses ```json.
                - No escribas explicaciones.
                - requiredSkills debe ser una lista de objetos con el campo skill.
                - optionalSkills debe ser una lista de strings.
                - responsibilities debe ser una lista de strings.
                - status debe ser ACTIVE.
                - qdrantPointId debe ser null.
                - id debe ser null.
                - createdAt debe ser null.

                Devuelve exactamente esta estructura:

                {
                  "id": null,
                  "title": null,
                  "area": null,
                  "vacantes": 1,
                  "seniority": null,
                  "description": null,
                  "minExperienceYears": 0,
                  "maxExperienceYears": 1,
                  "status": "ACTIVE",
                  "qdrantPointId": null,
                  "createdAt": null,
                  "requiredSkills": [
                    {
                      "id": null,
                      "skill": null,
                      "qdrantPointId": null,
                      "score": null
                    }
                  ],
                  "optionalSkills": [],
                  "responsibilities": []
                }

                Texto del usuario:
                %s
                """.formatted(text);

        UserMessage message = new UserMessage(prompt);

        ChatResponse response = chatModel.call(new Prompt(message));

        return response.getResult()
                .getOutput()
                .getText();
    }

    private void normalizeRequiredSkills(JobRoleJPA jobRole) {

        if (jobRole.getRequiredSkills() == null) {
            jobRole.setRequiredSkills(new ArrayList<>());
            return;
        }

        List<JobRoleRequiredSkillJPA> normalized = new ArrayList<>();

        for (JobRoleRequiredSkillJPA requiredSkill : jobRole.getRequiredSkills()) {

            if (requiredSkill.getSkill() == null || requiredSkill.getSkill().isBlank()) {
                continue;
            }

            JobRoleRequiredSkillJPA existingSkill = findExistingSkill(requiredSkill.getSkill());

            JobRoleRequiredSkillJPA skillToAdd = new JobRoleRequiredSkillJPA();

            if (existingSkill != null) {
                normalized.add(existingSkill);
            } else {
                skillToAdd.setSkill(requiredSkill.getSkill().trim());
                skillToAdd.setQdrantPointId(null);
                skillToAdd.setScore(null);
                normalized.add(skillToAdd);
            }

        }

        jobRole.setRequiredSkills(
                normalized.stream()
                        .filter(skill -> skill.getSkill() != null)
                        .collect(Collectors.toMap(
                                skill -> skill.getSkill().toLowerCase(),
                                skill -> skill,
                                (a, b) -> a))
                        .values()
                        .stream()
                        .toList());
    }

    private void normalizeOptionalSkills(JobRoleJPA jobRole) {

        if (jobRole.getOptionalSkills() == null) {
            jobRole.setOptionalSkills(new ArrayList<>());
            return;
        }

        List<String> normalized = new ArrayList<>();

        for (String skill : jobRole.getOptionalSkills()) {

            if (skill == null || skill.isBlank()) {
                continue;
            }

            JobRoleRequiredSkillJPA existingSkill = findExistingSkill(skill);

            if (existingSkill != null) {
                normalized.add(existingSkill.getSkill());
            } else {
                normalized.add(skill.trim());
            }
        }

        jobRole.setOptionalSkills(
                normalized.stream()
                        .distinct()
                        .toList());
    }

    private JobRoleRequiredSkillJPA findExistingSkill(String skill) {

        List<Double> vector = embeddingService.generateEmbedding("skill:" + skill);

        List<QdrantSearchResult> results = qdrantService.search(
                SKILL_COLLECTION,
                vector,
                1);

        if (!results.isEmpty()
                && results.get(0).getScore() >= SKILL_MATCH_THRESHOLD
                && results.get(0).getPayload() != null
                && results.get(0).getPayload().get("skillId") != null) {

            Long skillId = Long.valueOf(
                    results.get(0).getPayload().get("skillId").toString());

            return skillRepository.findById(skillId).orElse(null);
        }

        List<JobRoleRequiredSkillJPA> skills = skillRepository.findBySkillIgnoreCase(skill.trim());

        return skills.isEmpty() ? null : skills.get(0);
    }
}