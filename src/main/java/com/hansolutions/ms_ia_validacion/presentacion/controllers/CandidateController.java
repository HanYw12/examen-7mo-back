package com.hansolutions.ms_ia_validacion.presentacion.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl.CandidateService;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateJPA;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.ApiResponseDto;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.CandidateRequestDto;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/candidate")
public class CandidateController {

    @Autowired
    private CandidateService candidateService;

    @PostMapping
    @Operation(summary = "Crear un nuevo candidato")
    public ResponseEntity<ApiResponseDto<CandidateJPA>> createCandidate(
            @Valid @RequestBody CandidateRequestDto request) {

        CandidateJPA savedCandidate = candidateService.createCandidate(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.ok(savedCandidate, "/api/candidate"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un candidato existente")
    public ResponseEntity<ApiResponseDto<CandidateJPA>> updateCandidate(
            @Valid @RequestBody CandidateRequestDto request) {

        CandidateJPA updatedCandidate = candidateService.updateCandidate(request);

        return ResponseEntity.ok(
                ApiResponseDto.ok(updatedCandidate, "/api/candidate/"));
    }

    @GetMapping()
    @Operation(summary = "Obtener un candidato existente")
    public ResponseEntity<ApiResponseDto<CandidateJPA>> getCandidate() {
        CandidateJPA updatedCandidate = candidateService.getCandidate();
        return ResponseEntity.ok(
                ApiResponseDto.ok(updatedCandidate, "/api/candidate/"));
    }
}
