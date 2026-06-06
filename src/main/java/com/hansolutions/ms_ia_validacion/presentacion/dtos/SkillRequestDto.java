package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillRequestDto {
    private Long id;
    private String skill;
    private String skillType; // technical, soft, tool, language
    private String qdrantPointId;
}