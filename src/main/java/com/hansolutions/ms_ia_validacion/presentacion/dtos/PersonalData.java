package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonalData {

    private String name;

    private String email;

    private String phone;

    private String location;

    private List<String> links;
}