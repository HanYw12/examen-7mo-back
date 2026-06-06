package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Project {

    private String name;

    private String role;

    private String start_date;

    private String end_date;

    private List<String> technologies;

    private String description;
}