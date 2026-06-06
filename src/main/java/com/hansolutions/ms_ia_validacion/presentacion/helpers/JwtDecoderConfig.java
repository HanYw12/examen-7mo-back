package com.hansolutions.ms_ia_validacion.presentacion.helpers;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
// IMPORTA LA INTERFAZ CORRECTA
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

// Si quieres fijar explícitamente HS256, descomenta:
// import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

@Configuration
public class JwtDecoderConfig { // <- renombrada

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Bean
    public JwtDecoder jwtDecoder() { // <- ahora retorna la interfaz correcta
        SecretKey key = new SecretKeySpec(
                jwtSecret.getBytes(),
                "HmacSHA512");

        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS512) // 🔥 CLAVE
                .build();
    }
}
