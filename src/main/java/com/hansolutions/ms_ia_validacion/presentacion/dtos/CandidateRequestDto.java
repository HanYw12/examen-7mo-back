package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

import com.hansolutions.ms_ia_validacion.infraestructura.enums.EstadoUsers;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CandidateRequestDto {
    private String fullName;
    private String email;
    private String phone;
    private String location;
    private EstadoUsers estado;
    private String githubUrl;
    private String linkedinUrl;
    private String portfolioUrl;
    private String username;
    private List<ExperienceRequestDto> experiences;
    private List<SkillRequestDto> skills;
}
