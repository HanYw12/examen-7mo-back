package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl;

import java.io.InputStream;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateJPA;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CandidateDocumentAiService {

    private final CandidateAiService candidateAiService;

    public CandidateJPA generateFromDocument(MultipartFile file) throws Exception {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("El archivo está vacío");
        }

        String extractedText = extractTextWithTika(file);

        if (isTextPdf(extractedText)) {
            return candidateAiService.generateFromText(extractedText);
        }

        return candidateAiService.generateFromImages(file);
    }

    private String extractTextWithTika(MultipartFile file) throws Exception {
        try (InputStream inputStream = file.getInputStream()) {
            return new org.apache.tika.Tika().parseToString(inputStream);
        }
    }

    private boolean isTextPdf(String extractedText) {
        return extractedText != null && extractedText.trim().length() > 100;
    }
}