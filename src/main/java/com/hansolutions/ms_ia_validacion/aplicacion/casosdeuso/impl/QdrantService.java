package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.entradas.IQdrantService;
import com.hansolutions.ms_ia_validacion.presentacion.dtos.QdrantSearchResult;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class QdrantService implements IQdrantService {

    private final RestTemplate restTemplate;

    @Value("${qdrant.url}")
    private String qdrantUrl;

    public void createCollectionIfNotExists(String collectionName) {
        String url = qdrantUrl + "/collections/" + collectionName;

        Map<String, Object> body = Map.of(
                "vectors", Map.of(
                        "size", 768,
                        "distance", "Cosine"));

        try {
            restTemplate.put(url, body);
        } catch (Exception ignored) {
            // Si ya existe, Qdrant puede responder error. Lo ignoramos.
        }
    }

    public void saveVector(
            String collectionName,
            String id,
            List<Double> vector,
            Map<String, Object> payload) {
        String url = qdrantUrl + "/collections/" + collectionName + "/points";

        Map<String, Object> point = Map.of(
                "id", id,
                "vector", vector,
                "payload", payload);

        Map<String, Object> body = Map.of(
                "points", List.of(point));

        restTemplate.put(url, body);
    }

    public String saveVectorWithReturn(
            String collectionName,
            String id,
            List<Double> vector,
            Map<String, Object> payload) {

        try {
            String url = qdrantUrl + "/collections/" + collectionName + "/points";

            // Crear el punto
            Map<String, Object> point = Map.of(
                    "id", id,
                    "vector", vector,
                    "payload", payload);

            Map<String, Object> body = Map.of(
                    "points", List.of(point));

            // Realizar la petición PUT
            restTemplate.put(url, body);

            // Log de éxito
            System.out.println("Vector guardado exitosamente en Qdrant. ID: " + id);

            // Retornar el ID
            return id;

        } catch (Exception e) {
            System.err.println("Error guardando vector en Qdrant: " + e.getMessage());
            throw new RuntimeException("Error guardando vector en Qdrant", e);
        }
    }

    @Override
    public List<QdrantSearchResult> search(
            String collectionName,
            List<Double> vector,
            int limit) {

        String url = qdrantUrl + "/collections/" + collectionName + "/points/search";

        Map<String, Object> body = Map.of(
                "vector", vector,
                "limit", limit,
                "with_payload", true);

        Map response = restTemplate.postForObject(url, body, Map.class);

        if (response == null || response.get("result") == null) {
            return List.of();
        }

        List<Map<String, Object>> results = (List<Map<String, Object>>) response.get("result");

        return results.stream()
                .map(item -> new QdrantSearchResult(
                        String.valueOf(item.get("id")),
                        ((Number) item.get("score")).doubleValue(),
                        (Map<String, Object>) item.get("payload")))
                .toList();
    }
}