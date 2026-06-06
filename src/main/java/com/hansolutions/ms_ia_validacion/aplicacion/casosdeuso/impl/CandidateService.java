package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateExperienceJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.jpa.CandidateSkillJPA;
import com.hansolutions.ms_ia_validacion.infraestructura.repositorios.CandidateRepository;
import com.hansolutions.ms_ia_validacion.infraestructura.repositorios.CandidateSkillRepository;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.CandidateRequestDto;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.ExperienceRequestDto;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.SkillRequestDto;

import jakarta.transaction.Transactional;

@Service
public class CandidateService {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private CandidateSkillRepository skillRepository;

    @Transactional
    public CandidateJPA createCandidate(CandidateRequestDto request) {
        System.out.println("=== CREANDO CANDIDATO ===");
        System.out.println("FullName: " + request.getFullName());
        System.out.println("Email: " + request.getEmail());
        System.out.println("Skills recibidos: " + (request.getSkills() != null ? request.getSkills().size() : 0));
        System.out.println(
                "Experiencias recibidas: " + (request.getExperiences() != null ? request.getExperiences().size() : 0));

        // Crear entidad Candidate
        CandidateJPA candidate = CandidateJPA.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .location(request.getLocation())
                .githubUrl(request.getGithubUrl())
                .linkedinUrl(request.getLinkedinUrl())
                .portfolioUrl(request.getPortfolioUrl())
                .username(obtenerUsuarioActual())
                .build();

        candidate.setEstado(request.getEstado());

        // Procesar experiencias
        if (request.getExperiences() != null && !request.getExperiences().isEmpty()) {
            List<CandidateExperienceJPA> experiences = new ArrayList<>();

            for (ExperienceRequestDto exp : request.getExperiences()) {
                if (exp.getCompany() != null && !exp.getCompany().trim().isEmpty()) {
                    CandidateExperienceJPA experience = CandidateExperienceJPA.builder()
                            .company(exp.getCompany())
                            .position(exp.getPosition())
                            .description(exp.getDescription() != null ? exp.getDescription() : "")
                            .durationMonths(exp.getDuration())
                            .startDate(exp.getStartDate() != null ? LocalDate.parse(exp.getStartDate()) : null)
                            .endDate(exp.getEndDate() != null ? LocalDate.parse(exp.getEndDate()) : null)
                            .candidate(candidate)
                            .build();
                    experiences.add(experience);
                }
            }

            candidate.setExperiences(experiences);
        }

        // Procesar skills
        if (request.getSkills() != null && !request.getSkills().isEmpty()) {
            List<CandidateSkillJPA> skills = new ArrayList<>();

            for (SkillRequestDto skillDto : request.getSkills()) {
                if (skillDto.getSkill() != null && !skillDto.getSkill().trim().isEmpty()) {

                    CandidateSkillJPA skill = CandidateSkillJPA.builder()
                            .skill(skillDto.getSkill().trim())
                            .skillType(skillDto.getSkillType())
                            .qdrantPointId(skillDto.getQdrantPointId())
                            .candidate(candidate)
                            .build();

                    skills.add(skill);
                }
            }
            candidate.setSkills(skills);

        }

        return candidateRepository.save(candidate);
    }

    @Transactional
    public CandidateJPA updateCandidate(CandidateRequestDto request) {
        System.out.println("FullName: " + request.getFullName());
        System.out.println("Skills recibidos: " + (request.getSkills() != null ? request.getSkills().size() : 0));

        CandidateJPA existingCandidate = candidateRepository.findByUsername(obtenerUsuarioActual())
                .orElseThrow(
                        () -> new RuntimeException("Candidato no encontrado con username: " + obtenerUsuarioActual()));

        // Actualizar campos básicos
        existingCandidate.setFullName(request.getFullName());
        existingCandidate.setEmail(request.getEmail());
        existingCandidate.setPhone(request.getPhone());
        existingCandidate.setLocation(request.getLocation());
        existingCandidate.setEstado(request.getEstado());
        existingCandidate.setGithubUrl(request.getGithubUrl());
        existingCandidate.setLinkedinUrl(request.getLinkedinUrl());
        existingCandidate.setPortfolioUrl(request.getPortfolioUrl());
        existingCandidate.setUsername(request.getUsername());

        // Actualizar experiencias - Usando for loop tradicional
        if (request.getExperiences() != null) {
            // Limpiar experiencias existentes
            existingCandidate.getExperiences().clear();

            // Crear y agregar nuevas experiencias
            for (ExperienceRequestDto exp : request.getExperiences()) {
                if (exp.getCompany() != null && !exp.getCompany().trim().isEmpty()) {
                    CandidateExperienceJPA experience = CandidateExperienceJPA.builder()
                            .company(exp.getCompany())
                            .position(exp.getPosition())
                            .description(exp.getDescription() != null ? exp.getDescription() : "")
                            .durationMonths(exp.getDuration())
                            .startDate(exp.getStartDate() != null ? LocalDate.parse(exp.getStartDate()) : null)
                            .endDate(exp.getEndDate() != null ? LocalDate.parse(exp.getEndDate()) : null)
                            .candidate(existingCandidate)
                            .build();
                    existingCandidate.getExperiences().add(experience);
                }
            }
        }

        // Actualizar skills - IMPORTANTE: NO usar setSkills, solo modificar la
        // colección
        if (request.getSkills() != null) {
            // Limpiar skills existentes
            existingCandidate.getSkills().clear();

            // Agregar nuevos skills
            for (SkillRequestDto skillDto : request.getSkills()) {
                if (skillDto.getSkill() != null && !skillDto.getSkill().trim().isEmpty()) {
                    CandidateSkillJPA skill;

                    if (skillDto.getId() != null && skillDto.getId() > 0) {
                        skill = skillRepository.findById(skillDto.getId())
                                .orElseGet(() -> createNewSkill(skillDto.getSkill().trim()));
                    } else {
                        skill = skillRepository.findBySkillIgnoreCase(skillDto.getSkill().trim())
                                .orElseGet(() -> createNewSkill(skillDto.getSkill().trim()));
                    }

                    existingCandidate.getSkills().add(skill); // ← Usar add, NO setSkills
                }
            }
        }

        System.out.println("Actualizando candidato con " + existingCandidate.getExperiences().size()
                + " experiencias y " + existingCandidate.getSkills().size() + " skills");
        return candidateRepository.save(existingCandidate);
    }

    public CandidateJPA getCandidateById(Long id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidato no encontrado con ID: " + id));
    }

    public List<CandidateJPA> getAllCandidates() {
        return candidateRepository.findAll();
    }

    @Transactional
    public void deleteCandidate(Long id) {
        CandidateJPA candidate = getCandidateById(id);
        candidateRepository.delete(candidate);
    }

    private CandidateSkillJPA createNewSkill(String skillName) {
        System.out.println("Creando nuevo skill: " + skillName);
        CandidateSkillJPA newSkill = CandidateSkillJPA.builder()
                .skill(skillName.trim())
                .build();
        return skillRepository.save(newSkill);
    }

    private String obtenerUsuarioActual() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated())
            return "system";

        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            return jwt.getSubject();
        }
        return auth.getName();
    }

    public CandidateJPA getCandidate() {
        String username = obtenerUsuarioActual();
        return candidateRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Candidato no encontrado con username: " + username));

    }
}