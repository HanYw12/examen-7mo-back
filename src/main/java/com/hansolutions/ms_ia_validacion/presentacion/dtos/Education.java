package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Education {

    private String institution;

    private String degree;

    private String description;

    private String field_of_study;

    private String start_date;

    private String end_date;

    private String status;
}