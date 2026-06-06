package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QdrantSearchResult {

    private String id;
    private Double score;
    private Map<String, Object> payload;
}