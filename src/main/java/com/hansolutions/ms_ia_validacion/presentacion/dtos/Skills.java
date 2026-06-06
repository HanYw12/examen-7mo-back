package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Skills {

    private List<String> technical;

    private List<String> soft;

    private List<String> languages;

    private List<String> tools;
}