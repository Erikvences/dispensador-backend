
package com.utsem.app.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;

import com.utsem.app.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT u FROM Usuario u WHERE u.clvUsuario = :clvUsuario")
	Optional<Usuario> findByClvUsuarioForUpdate(String clvUsuario);
	
    Optional<Usuario> findByMatriculausu(String matriculausu);

    Optional<Usuario> findByClvUsuario(String clvUsuario);

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByMatriculausu(String matriculausu);

    boolean existsByCorreo(String correo);

    long count();

    List<Usuario> findAll();
}
