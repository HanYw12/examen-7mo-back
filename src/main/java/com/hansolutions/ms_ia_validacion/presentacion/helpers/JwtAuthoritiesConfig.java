package com.hansolutions.ms_ia_validacion.presentacion.helpers;


import java.util.*;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

@Configuration
public class JwtAuthoritiesConfig {

  @Bean
  JwtAuthenticationConverter jwtAuthenticationConverter() {
    var conv = new JwtAuthenticationConverter();
    conv.setJwtGrantedAuthoritiesConverter((Converter<Jwt, Collection<GrantedAuthority>>) this::toAuthorities);
    // también podrías: conv.setJwtGrantedAuthoritiesConverter(jwt ->
    // toAuthorities(jwt));
    return conv;
  }

  private Collection<GrantedAuthority> toAuthorities(Jwt jwt) {
    List<GrantedAuthority> auths = new ArrayList<>();

    // Roles (ej. Keycloak realm roles)
    List<String> authorities = jwt.getClaimAsStringList("authorities");
    if (authorities != null) {
      for (String a : authorities) {
        auths.add(new SimpleGrantedAuthority(a));
      }
    }
    return auths;
  }
}
