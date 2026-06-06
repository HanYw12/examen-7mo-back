package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfessionalProfile {

    private String declared_role;

    private Double declared_years_experience;

    private String main_specialty;

    private String seniority;
}