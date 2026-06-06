package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Validation {

    private Double calculated_total_experience_years;

    private Boolean has_date_conflicts;

    private List<String> overlaps;

    private List<String> employment_gaps;

    private List<String> inconsistencies;

    private List<String> warnings;

    private Integer consistency_score;

    private String summary;
}