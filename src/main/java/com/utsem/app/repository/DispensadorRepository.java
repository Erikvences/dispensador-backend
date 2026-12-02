package com.utsem.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.utsem.app.model.Dispensador;

import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface DispensadorRepository extends JpaRepository<Dispensador, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Dispensador d WHERE d.clvDispensador = :clvDispensador")
    Optional<Dispensador> findByIdForUpdate(String clvDispensador);

}
