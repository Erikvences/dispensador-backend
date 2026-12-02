package com.utsem.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.utsem.app.model.Notificacion;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findAllByOrderByFechaDesc();

    long countByLeidaFalse();

    List<Notificacion> findByClvUsuarioOrderByFechaDesc(String clvUsuario);

    List<Notificacion> findByClvUsuarioAndLeidaFalseOrderByFechaDesc(String clvUsuario);

    long countByClvUsuarioAndLeidaFalse(String clvUsuario);
}
