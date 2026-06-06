package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.entradas.IDocumentAuthenticityService;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.DocumentAnalysisResponse;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.QdrantSearchResult;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentAuthenticityService implements IDocumentAuthenticityService {

    private static final String JOB_ROLE_COLLECTION = "jobrolevector";
    private static final double SKILL_MATCH_THRESHOLD = 0.90;

    private final ChatModel chatModel;
    @Autowired
    private final EmbeddingService embeddingService;
    @Autowired
    private final QdrantService qdrantService;

    public Map<String, Object> analyze(MultipartFile file) throws Exception {

        String extractedText = extractTextWithTika(file);

        String result;

        if (isTextPdf(extractedText)) {
            result = analyzeAsText(extractedText);
        } else {
            result = analyzeAsImages(file);
        }

        ObjectMapper mapper = new ObjectMapper();

        DocumentAnalysisResponse response = mapper.readValue(
                result,
                DocumentAnalysisResponse.class);

        List<Map<String, Object>> skillMatches = validateSkillsWithQdrant(response);

        return Map.of(
                "success", true,
                "candidate", response,
                "skillMatches", skillMatches);
    }

    private List<Map<String, Object>> validateSkillsWithQdrant(
            DocumentAnalysisResponse response) {

        if (response.getSkills() == null ||
                response.getSkills().getTechnical() == null) {
            return List.of();
        }

        List<String> validatedSkills = new ArrayList<>();
        List<Map<String, Object>> matches = new ArrayList<>();

        for (String skill : response.getSkills().getTechnical()) {

            if (skill == null || skill.isBlank()) {
                continue;
            }

            List<Double> vector = embeddingService.generateEmbedding("skill:" + skill);

            List<QdrantSearchResult> results = qdrantService.search(
                    JOB_ROLE_COLLECTION,
                    vector,
                    1);

            if (!results.isEmpty()
                    && results.get(0).getScore() >= SKILL_MATCH_THRESHOLD
                    && results.get(0).getPayload() != null
                    && results.get(0).getPayload().get("skill") != null) {

                QdrantSearchResult bestMatch = results.get(0);

                String matchedSkill = bestMatch.getPayload()
                        .get("skill")
                        .toString();

                validatedSkills.add(matchedSkill);

                matches.add(Map.of(
                        "inputSkill", skill,
                        "matchedSkill", matchedSkill,
                        "score", bestMatch.getScore()));

            } else {
                validatedSkills.add(skill.trim());

                matches.add(Map.of(
                        "inputSkill", skill,
                        "matchedSkill", skill.trim(),
                        "score", 0));
            }
        }

        response.getSkills().setTechnical(
                validatedSkills.stream()
                        .distinct()
                        .toList());

        return matches;
    }

    private boolean isTextPdf(String text) {
        return text != null && text.trim().length() > 150;
    }

    private String extractTextWithTika(MultipartFile file) throws Exception {

        try (InputStream inputStream = file.getInputStream()) {

            BodyContentHandler handler = new BodyContentHandler(-1);
            Metadata metadata = new Metadata();
            AutoDetectParser parser = new AutoDetectParser();
            ParseContext context = new ParseContext();

            parser.parse(inputStream, handler, metadata, context);

            return handler.toString();
        }
    }

    private String analyzeAsText(String text) {
        String prompt = """
                Eres un sistema extractor de datos de currículums.

                Analiza y divide la información en secciones estructuradas.
                También valida si las experiencias laborales son coherentes entre sí.

                Debes revisar:
                1. Fechas de inicio y fin de cada experiencia.
                2. Solapamientos entre trabajos.
                3. Huecos laborales importantes.
                4. Si los años de experiencia declarados coinciden con las fechas reales.
                5. Si el seniority declarado es coherente con la experiencia.
                6. Si las tecnologías mencionadas cuadran con los cargos y fechas.
                7. Si hay fechas futuras, inválidas o inconsistentes.
                8. Si hay cargos simultáneos que parezcan poco realistas.
                9. Si la educación y certificaciones cuadran cronológicamente.
                10. Si hay señales de exageración o inconsistencias.

                IMPORTANTE:
                - Responde únicamente JSON válido.
                - No escribas introducciones como "Aquí tienes".
                - No uses markdown.
                - No uses ```json.
                - No pongas JSON dentro de texto.
                - Si no sabes un dato, usa null.
                - No inventes fechas.
                - Si una duración dice "2 años", ponla en duration_months, no en end_date.
                - start_date y end_date deben ser fechas o null.

                Devuelve exactamente esta estructura:

                {
                  "personal_data": {
                    "name": null,
                    "email": null,
                    "phone": null,
                    "location": null,
                    "links": []
                  },
                  "professional_profile": {
                    "declared_role": null,
                    "declared_years_experience": null,
                    "main_specialty": null,
                    "seniority": null
                  },
                  "experience": [
                    {
                      "company": null,
                      "position": null,
                      "start_date": null,
                      "end_date": null,
                      "duration_months": null,
                      "employment_type": null,
                      "technologies": [],
                      "responsibilities": [],
                      "achievements": []
                    }
                  ],
                  "education": [
                    "institution":null,
                    "degree":null,
                    "description":null,
                    "field_of_study":null,
                    "start_date":null,
                    "end_date":null,
                    "status":null,
                  ],
                  "skills": {
                    "technical": [],
                    "soft": [],
                    "languages": [],
                    "tools": []
                  },
                  "certifications": [
                    "name":null,
                    "issuer":null,
                    "issue_date":null,
                    "expiration_date":null,
                     ],
                  "projects": [
                    "name":null,
                    "role":null,
                    "start_date":null,
                    "end_date":null,
                    "technologies":null,
                    "description":[]
                  ],
                  "validation": {
                    "calculated_total_experience_years": null,
                    "has_date_conflicts": false,
                    "overlaps": [],
                    "employment_gaps": [],
                    "inconsistencies": [],
                    "warnings": [],
                    "consistency_score": 0,
                    "summary": null
                  }
                }

                CURRÍCULUM:
                %s
                """.formatted(text);

        UserMessage message = new UserMessage(prompt);

        ChatResponse response = chatModel.call(new Prompt(message));

        return response.getResult()
                .getOutput()
                .getText();
    }

    private String analyzeAsImages(MultipartFile file) throws Exception {

        List<Media> images = convertPdfToImages(file);

        String prompt = """
                        Eres un sistema extractor de datos de currículums.

                Analiza y divide la información en secciones estructuradas.
                También valida si las experiencias laborales son coherentes entre sí.

                Debes revisar:
                1. Fechas de inicio y fin de cada experiencia.
                2. Solapamientos entre trabajos.
                3. Huecos laborales importantes.
                4. Si los años de experiencia declarados coinciden con las fechas reales.
                5. Si el seniority declarado es coherente con la experiencia.
                6. Si las tecnologías mencionadas cuadran con los cargos y fechas.
                7. Si hay fechas futuras, inválidas o inconsistentes.
                8. Si hay cargos simultáneos que parezcan poco realistas.
                9. Si la educación y certificaciones cuadran cronológicamente.
                10. Si hay señales de exageración o inconsistencias.

                IMPORTANTE:
                - Responde únicamente JSON válido.
                - No escribas introducciones como "Aquí tienes".
                - No uses markdown.
                - No uses ```json.
                - No pongas JSON dentro de texto.
                - Si no sabes un dato, usa null.
                - No inventes fechas.
                - Si una duración dice "2 años", ponla en duration_months, no en end_date.
                - start_date y end_date deben ser fechas o null.

                Devuelve exactamente esta estructura:

                {
                    "personal_data": {
                    "name": null,
                    "email": null,
                    "phone": null,
                    "location": null,
                    "links": []
                    },
                    "professional_profile": {
                    "declared_role": null,
                    "declared_years_experience": null,
                    "main_specialty": null,
                    "seniority": null
                    },
                    "experience": [
                    {
                        "company": null,
                        "position": null,
                        "start_date": null,
                        "end_date": null,
                        "duration_months": null,
                        "employment_type": null,
                        "technologies": [],
                        "responsibilities": [],
                        "achievements": []
                    }
                    ],
                    "education": [],
                    "skills": {
                    "technical": [],
                    "soft": [],
                    "languages": [],
                    "tools": []
                    },
                    "certifications": [],
                    "projects": [],
                    "validation": {
                    "calculated_total_experience_years": null,
                    "has_date_conflicts": false,
                    "overlaps": [],
                    "employment_gaps": [],
                    "inconsistencies": [],
                    "warnings": [],
                    "consistency_score": 0,
                    "summary": null
                    }
                }

                CURRÍCULUM:
                %s
                """;

        UserMessage message = UserMessage.builder()
                .text(prompt)
                .media(images)
                .build();

        ChatResponse response = chatModel.call(new Prompt(List.of(message)));

        System.out.println("response" + response.getResult()
                .getOutput()
                .getText());
        return response.getResult()
                .getOutput()
                .getText();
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

    private String limitText(String text) {
        int maxLength = 12000;

        if (text.length() <= maxLength) {
            return text;
        }

        return text.substring(0, maxLength);
    }
}