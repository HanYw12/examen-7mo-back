package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.entradas;

import java.util.List;
import java.util.Map;

import com.hansolutions.ms_ia_validacion.presentacion.dtos.QdrantSearchResult;

public interface IQdrantService {
    void createCollectionIfNotExists(String collectionName);

    void saveVector(
            String collectionName,
            String id,
            List<Double> vector,
            Map<String, Object> payload);

    List<QdrantSearchResult> search(
            String collectionName,
            List<Double> vector,
            int limit);
}
