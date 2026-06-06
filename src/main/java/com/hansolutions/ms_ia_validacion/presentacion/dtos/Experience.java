package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Experience {

    private String company;

    private String position;

    private String start_date;

    private String end_date;

    private Integer duration_months;

    private String employment_type;

    private List<String> technologies;

    private List<String> responsibilities;

    private List<String> achievements;
}