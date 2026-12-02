package com.utsem.app.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.utsem.app.model.VerificacionCorreo;

public interface VerificacionCorreoRepository extends JpaRepository<VerificacionCorreo, Long> {

    List<VerificacionCorreo> findByCorreoAndEstado(String correo, String estado);

    Optional<VerificacionCorreo> findFirstByCorreoAndEstadoOrderByFechaCreacionDesc(
            String correo, String estado);

    Optional<VerificacionCorreo> findFirstByCorreoOrderByFechaCreacionDesc(String correo);

    // Último registro pendiente reutilizable para reenviar (aunque su envío haya fallado).
    Optional<VerificacionCorreo> findFirstByCorreoAndPasswordHashIsNotNullAndEstadoNotOrderByFechaCreacionDesc(
            String correo, String estado);

    long countByCorreoAndFechaCreacionAfter(String correo, LocalDateTime desde);

    // Solo toca la tabla de verificaciones; nunca la de usuarios.
    @Modifying
    @Query("DELETE FROM VerificacionCorreo v WHERE v.fechaCreacion < :limite")
    int eliminarAnterioresA(LocalDateTime limite);
}
