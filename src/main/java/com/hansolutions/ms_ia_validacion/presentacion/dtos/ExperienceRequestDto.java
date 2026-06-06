package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExperienceRequestDto {
    private String company;
    private String position;
    private String description;
    private Integer duration;
    private String startDate;
    private String endDate;
}