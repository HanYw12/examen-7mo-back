package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.entradas;

import java.util.List;

public interface IEmbeddingService {
    List<Double> generateEmbedding(String text);
}
