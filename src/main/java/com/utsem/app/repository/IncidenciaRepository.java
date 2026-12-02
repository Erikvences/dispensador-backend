package com.utsem.app.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.utsem.app.model.Incidencia;

@Repository
public interface IncidenciaRepository extends JpaRepository<Incidencia, String> {

    List<Incidencia> findByClvUsuario(String clvUsuario);

    List<Incidencia> findByClvUsuarioAndTipoIncidencia(String clvUsuario, String tipoIncidencia);

    Optional<Incidencia> findByClvSesionQrAndTipoIncidencia(String clvSesionQr, String tipoIncidencia);

    long countByClvUsuario(String clvUsuario);

    long countByClvUsuarioAndEstado(String clvUsuario, String estado);

    List<Incidencia> findByClvUsuarioOrderByFechaRegistroDesc(String clvUsuario);
}
