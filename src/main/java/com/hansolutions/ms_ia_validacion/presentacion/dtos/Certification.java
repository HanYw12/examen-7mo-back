package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Certification {

    private String name;

    private String issuer;

    private String issue_date;

    private String expiration_date;
}