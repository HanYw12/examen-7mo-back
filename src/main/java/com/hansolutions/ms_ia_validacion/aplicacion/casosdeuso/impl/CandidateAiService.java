package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateExperienceJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateSkillJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.repositorios.CandidateSkillRepository;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.QdrantSearchResult;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class CandidateAiService {

    private static final String SKILL_COLLECTION = "jobrolevector";
    private static final double SKILL_MATCH_THRESHOLD = 0.90;

    private final ChatModel chatModel;
    private final ObjectMapper objectMapper;
    private final EmbeddingService embeddingService;
    private final QdrantService qdrantService;
    private final CandidateSkillRepository skillRepository;

    public CandidateJPA generateFromText(String text) {
        try {
            String aiResponse = generateCandidateJson(text);

            CandidateJPA candidate = objectMapper.readValue(
                    aiResponse,
                    CandidateJPA.class);

            candidate.setId(null);

            normalizeExperiences(candidate);
            normalizeSkills(candidate);

            return candidate;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Error generando candidato desde IA: " + e.getMessage(),
                    e);
        }
    }

    public CandidateJPA generateFromImages(MultipartFile file) {
        try {
            String aiResponse = generateCandidateJsonFromImages(file);

            CandidateJPA candidate = objectMapper.readValue(
                    aiResponse,
                    CandidateJPA.class);

            candidate.setId(null);

            normalizeExperiences(candidate);
            normalizeSkills(candidate);

            return candidate;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Error generando candidato desde imagen: " + e.getMessage(),
                    e);
        }
    }

    private String generateCandidateJson(String text) {

        String prompt = """
                Eres un experto en recursos humanos y análisis de hojas de vida.

                A partir del siguiente CV, genera un candidato en formato JSON válido.

                IMPORTANTE:
                - Responde únicamente JSON válido.
                - No uses markdown.
                - No uses ```json.
                - No escribas explicaciones.
                - No inventes información.
                - Si un dato no existe, usa null.
                - id debe ser null.
                - candidate dentro de experiences debe ser null.
                - candidate dentro de skills debe ser null.
                - qdrantPointId debe ser null si no existe.
                - skills debe ser una lista de objetos.
                - experiences debe ser una lista de objetos.
                - Las fechas deben venir en formato yyyy-MM-dd.
                - durationMonths debe ser calculado si existen fechas.

                Devuelve exactamente esta estructura:

                {
                  "id": null,
                  "fullName": null,
                  "email": null,
                  "phone": null,
                  "location": null,
                  "linkedinUrl": null,
                  "githubUrl": null,
                  "portfolioUrl": null,
                  "username": null,
                  "experiences": [
                    {
                      "id": null,
                      "candidate": null,
                      "company": null,
                      "position": null,
                      "startDate": null,
                      "endDate": null,
                      "durationMonths": null,
                      "employmentType": null,
                      "responsibilities": null,
                      "achievements": null
                    }
                  ],
                  "skills": [
                    {
                      "id": null,
                      "candidate": null,
                      "skill": null,
                      "skillType": null,
                      "qdrantPointId": null
                    }
                  ]
                }

                Texto del CV:
                %s
                """.formatted(text);

        UserMessage message = new UserMessage(prompt);

        ChatResponse response = chatModel.call(new Prompt(message));

        return response.getResult()
                .getOutput()
                .getText();
    }

    private String generateCandidateJsonFromImages(MultipartFile file) throws Exception {

        Media media = Media.builder()
                .mimeType(MimeType.valueOf("application/pdf"))
                .data(file.getBytes())
                .build();

        String prompt = """
                Eres un experto en recursos humanos y análisis de hojas de vida.

                Analiza las imágenes del CV y genera un candidato en formato JSON válido.

                IMPORTANTE:
                - Responde únicamente JSON válido.
                - No uses markdown.
                - No uses ```json.
                - No escribas explicaciones.
                - No inventes información.
                - Si un dato no existe, usa null.
                - id debe ser null.
                - candidate dentro de experiences debe ser null.
                - candidate dentro de skills debe ser null.
                - qdrantPointId debe ser null.
                - Las fechas deben venir en formato yyyy-MM-dd.
                - durationMonths debe ser calculado si existen fechas.
                - responsibilities debe ser texto, no lista.
                - achievements debe ser texto, no lista.
                - skills debe ser una lista de objetos.
                - experiences debe ser una lista de objetos.
                - skillType solo puede ser: technical, soft, tool, language.

                Devuelve exactamente esta estructura:

                {
                  "id": null,
                  "fullName": null,
                  "email": null,
                  "phone": null,
                  "location": null,
                  "linkedinUrl": null,
                  "githubUrl": null,
                  "portfolioUrl": null,
                  "username": null,
                  "experiences": [
                    {
                      "id": null,
                      "candidate": null,
                      "company": null,
                      "position": null,
                      "startDate": null,
                      "endDate": null,
                      "durationMonths": null,
                      "employmentType": null,
                      "responsibilities": null,
                      "achievements": null
                    }
                  ],
                  "skills": [
                    {
                      "id": null,
                      "candidate": null,
                      "skill": null,
                      "skillType": null,
                      "qdrantPointId": null
                    }
                  ]
                }

                CURRÍCULUM:
                """;

        UserMessage message = UserMessage.builder()
                .text(prompt)
                .media(media)
                .build();

        ChatResponse response = chatModel.call(new Prompt(List.of(message)));

        return response.getResult()
                .getOutput()
                .getText();
    }

    private void normalizeExperiences(CandidateJPA candidate) {

        if (candidate.getExperiences() == null) {
            candidate.setExperiences(new ArrayList<>());
            return;
        }

        List<CandidateExperienceJPA> normalized = new ArrayList<>();

        for (CandidateExperienceJPA experience : candidate.getExperiences()) {

            if (experience.getCompany() == null && experience.getPosition() == null) {
                continue;
            }

            experience.setId(null);
            experience.setCandidate(null);

            normalized.add(experience);
        }

        candidate.setExperiences(normalized);
    }

    private void normalizeSkills(CandidateJPA candidate) {

        if (candidate.getSkills() == null) {
            candidate.setSkills(new ArrayList<>());
            return;
        }

        List<CandidateSkillJPA> normalized = new ArrayList<>();

        for (CandidateSkillJPA skill : candidate.getSkills()) {

            if (skill.getSkill() == null || skill.getSkill().isBlank()) {
                continue;
            }

            CandidateSkillJPA existingSkill = findExistingSkill(skill.getSkill());

            if (existingSkill != null) {
                existingSkill.setCandidate(candidate);
                existingSkill.setId(null);
                normalized.add(existingSkill);
            } else {
                CandidateSkillJPA skillToAdd = new CandidateSkillJPA();
                skillToAdd.setCandidate(candidate);
                // Crear nuevo skill
                String pointId = UUID.randomUUID().toString();

                // Generar embedding para el skill
                List<Double> skillVector = embeddingService.generateEmbedding(skill.getSkill().trim());

                // Crear payload para Qdrant
                Map<String, Object> payloadSkill = Map.of(
                        "type", "candidate_skill",
                        "skill", skill.getSkill().trim(),
                        "skillType", skill.getSkillType() != null ? skill.getSkillType() : "technical",
                        "skillId", 0, // Temporal, se actualizará después
                        "candidateId", 0 // Temporal, se actualizará después
                );

                // Guardar en Qdrant
                String savedPointId = qdrantService.saveVectorWithReturn(
                        SKILL_COLLECTION,
                        pointId,
                        skillVector,
                        payloadSkill);

                // Crear entidad skill
                skillToAdd = CandidateSkillJPA.builder()
                        .skill(skill.getSkill().trim())
                        .skillType(skill.getSkillType())
                        .qdrantPointId(savedPointId)
                        .build();

                normalized.add(skillToAdd);
            }

        }

        candidate.setSkills(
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

    private CandidateSkillJPA findExistingSkill(String skill) {

        String normalizedSkill = skill.trim();
        CandidateSkillJPA skillResponse = skillRepository.findBySkillIgnoreCase(normalizedSkill).orElse(null);

        if (skillResponse != null) {
            return skillResponse;
        }

        List<Double> vector = embeddingService.generateEmbedding("skill:" + normalizedSkill);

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

        return null;
    }

    private List<Media> convertPdfToImages(MultipartFile file) throws Exception {
        List<Media> images = new ArrayList<>();

        try (PDDocument document = PDDocument.load(file.getBytes())) {

            PDFRenderer renderer = new PDFRenderer(document);

            int maxPages = Math.min(document.getNumberOfPages(), 5);

            for (int page = 0; page < maxPages; page++) {

                final int currentPage = page;

                BufferedImage bufferedImage = renderer.renderImageWithDPI(currentPage, 200);

                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

                ImageIO.write(bufferedImage, "png", outputStream);

                byte[] imageBytes = outputStream.toByteArray();

                ByteArrayResource imageResource = new ByteArrayResource(imageBytes) {
                    @Override
                    public String getFilename() {
                        return "page-" + currentPage + ".png";
                    }
                };

                images.add(new Media(
                        MimeTypeUtils.IMAGE_PNG,
                        imageResource));
            }
        }

        return images;
    }
}