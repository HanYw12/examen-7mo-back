package com.hansolutions.ms_ia_validacion.aplicacion.casosdeuso.entradas;

import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

public interface IDocumentAuthenticityService {
    Map<String, Object> analyze(MultipartFile file) throws Exception;;
}
