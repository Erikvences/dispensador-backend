package com.utsem.app.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.utsem.app.model.BloqueoTemporal;

@Repository
public interface BloqueoTemporalRepository extends JpaRepository<BloqueoTemporal, String> {

    Optional<BloqueoTemporal> findByClvUsuario(String clvUsuario);

    Optional<BloqueoTemporal> findByClvUsuarioAndEstado(String clvUsuario, String estado);

    List<BloqueoTemporal> findByClvUsuarioOrderByFechaCreacionDesc(String clvUsuario);

    List<BloqueoTemporal> findByEstadoOrderByFechaCreacionDesc(String estado);

    List<BloqueoTemporal> findByClvAdminOrderByFechaCreacionDesc(String clvAdmin);
}
