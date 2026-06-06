package com.hansolutions.ms_ia_validacion.infraestructura.jpa;

import java.time.LocalDateTime;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.Version;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.hansolutions.ms_ia_validacion.infraestructura.enums.EstadoUsers;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Data;

@MappedSuperclass
@Data
// @Audited
public abstract class AuditableJPA {

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime fechaCreacion;

    @UpdateTimestamp
    private LocalDateTime fechaModificacion;

    @Column(updatable = false)
    private String usuarioCreacion;

    private String usuarioModificacion;

    @Version
    @Column(nullable = false) // Evita que la versión sea null
    @ColumnDefault("0")
    private Long version = 0L; // Inicializa en 0

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(255) default 'ACTIVO'")
    private EstadoUsers estado = EstadoUsers.ACTIVO;

    @Column(name = "transaccion_id")
    private String transaccionId; // Nuevo campo para identificar la transacción

    @PrePersist
    protected void onCreate() {
        this.usuarioCreacion = obtenerUsuarioActual();
        // this.estado = EstadoUsers.PENDIENTE; // Se crea como ACTIVO
    }

    @PreUpdate
    protected void onUpdate() {
        this.usuarioModificacion = obtenerUsuarioActual();
    }

    // obtiene el usuario del jwt
    private String obtenerUsuarioActual() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated())
            return "system";

        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            return jwt.getSubject();
        }
        return auth.getName();// Aquí integrarías Spring Security para obtener el usuario autenticado
    }
}
