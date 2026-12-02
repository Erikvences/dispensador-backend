package com.utsem.app.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.utsem.app.model.SesionQR;

import jakarta.persistence.LockModeType;

public interface SesionQRRepository extends JpaRepository<SesionQR, String> {

	Optional<SesionQR> findByClvUsuarioAndEstadoIn(
	        String clvUsuario,
	        List<String> estados
	);

    Optional<SesionQR> findByTokenQR(String tokenQR);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SesionQR s WHERE s.tokenQR = :tokenQR")
    Optional<SesionQR> findByTokenQRForUpdate(String tokenQR);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SesionQR s WHERE s.clvUsuario = :clvUsuario AND s.estado IN :estados")
    Optional<SesionQR> findByClvUsuarioAndEstadoInForUpdate(String clvUsuario, List<String> estados);
    
    Optional<SesionQR> findFirstByClvUsuarioAndEstadoAndFechaCreacionAfterOrderByFechaCreacionDesc(
            String clvUsuario, String estado, LocalDateTime fechaCreacion);

    List<SesionQR> findAllByOrderByClvSesionDesc();

    
}
