package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.entradas.IEmbeddingService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmbeddingService implements IEmbeddingService {

        private final RestTemplate restTemplate;

        @Value("${ollama.url:http://localhost:11434}")
        private String ollamaUrl;

        @Override
        public List<Double> generateEmbedding(String text) {

                String url = ollamaUrl + "/api/embeddings";

                Map<String, Object> request = Map.of(
                                "model", "embeddinggemma",
                                "prompt", text);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

                ResponseEntity<Map> response = restTemplate.exchange(
                                url,
                                HttpMethod.POST,
                                entity,
                                Map.class);

                if (response.getBody() == null) {
                        throw new RuntimeException("Embedding response is null");
                }

                Object embeddingObject = response.getBody().get("embedding");

                if (embeddingObject == null) {
                        throw new RuntimeException("Embedding not found");
                }

                List<?> rawList = (List<?>) embeddingObject;

                return rawList.stream()
                                .map(v -> ((Number) v).doubleValue())
                                .toList();
        }
}