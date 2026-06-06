package com.hansolutions.ms_ia_validacion.presentacion.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl.CandidateAiService;
import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl.CandidateDocumentAiService;
import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl.DocumentAuthenticityService;
import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl.JobRoleAiService;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.JobRoleJPA;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.ApiResponseDto;

@RestController
@RequestMapping("/api/ia")
public class IaController {

    @Autowired
    private DocumentAuthenticityService dAuthenticityService;

    @Autowired
    private JobRoleAiService jobRoleAiService;

    @Autowired
    private CandidateAiService candidateAiService;

    @Autowired
    private CandidateDocumentAiService candidateDocumentAiService;

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponseDto<Map<String, Object>> analiceDocument(
            @RequestParam("file") MultipartFile file) throws Exception {

        if (file.isEmpty()) {
            throw new RuntimeException("El archivo está vacío");
        }

        Map<String, Object> result = dAuthenticityService.analyze(file);

        return ApiResponseDto.ok(
                result,
                "/api/documents/analyze");
    }

    // @PostMapping(value = "/analyze-candidate", consumes =
    // MediaType.MULTIPART_FORM_DATA_VALUE, produces =
    // MediaType.APPLICATION_JSON_VALUE)
    // public ApiResponseDto<CandidateJPA> analyzeCandidate(
    // @RequestParam("cv") MultipartFile cv,
    // @RequestParam("jobDescription") MultipartFile jobDescription)
    // throws Exception {

    // if (cv.isEmpty()) {
    // throw new RuntimeException("El CV está vacío");
    // }

    // if (jobDescription.isEmpty()) {
    // throw new RuntimeException("La descripción del puesto está vacía");
    // }

    // CandidateJPA result = candidateAiService.analyze(cv, jobDescription);

    // return ApiResponseDto.ok(
    // result,
    // "/api/candidates/analyze-candidate");
    // }

    @PostMapping(value = "/generate-candidate-from-documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponseDto<CandidateJPA> generateCandidateFromDocuments(@RequestParam("files") List<MultipartFile> files)
            throws Exception {

        if (files == null || files.isEmpty()) {
            throw new RuntimeException("Debe enviar al menos un archivo");
        }

        MultipartFile firstFile = files.get(0);

        if (firstFile == null || firstFile.isEmpty()) {
            throw new RuntimeException("El primer archivo está vacío");
        }

        CandidateJPA result = candidateDocumentAiService.generateFromDocument(firstFile);

        return ApiResponseDto.ok(
                result,
                "/api/ia/generate-candidate-from-documents");
    }

    // @PostMapping("/preview")
    // public ResponseEntity<CandidatePreviewResponse> previewCandidate(
    // @RequestParam("file") MultipartFile file) {
    // CandidatePreviewResponse response = candidateService.previewCandidate(file);
    // return ResponseEntity.ok(response);
    // }

    // @PostMapping
    // public ResponseEntity<CandidateResponse> saveCandidate(
    // @RequestBody CandidateSaveRequest request) {
    // CandidateResponse response = candidateService.saveCandidate(request);
    // return ResponseEntity.ok(response);
    // }

    @PostMapping("/generate-job-from-text")
    public ApiResponseDto<JobRoleJPA> generateJobRoleFromText(
            @RequestBody Map<String, String> request) {

        String text = request.get("text");

        if (text == null || text.isBlank()) {
            throw new RuntimeException("El texto es obligatorio");
        }

        JobRoleJPA result = jobRoleAiService.generateFromText(text);

        return ApiResponseDto.ok(
                result,
                "/api/job-roles/generate-job-from-text");
    }

    @PostMapping("/generate-candidate-from-text")
    public ApiResponseDto<CandidateJPA> generateCandidateFromText(
            @RequestBody Map<String, String> request) {

        String text = request.get("text");

        if (text == null || text.isBlank()) {
            throw new RuntimeException("El texto es obligatorio");
        }

        CandidateJPA result = candidateAiService.generateFromText(text);

        return ApiResponseDto.ok(
                result,
                "/api/candidates/generate-candidate-from-text");
    }
}