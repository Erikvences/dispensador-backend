package com.utsem.app.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.utsem.app.dto.HistorialConsumoDTO;
import com.utsem.app.model.RegistroConsumo;

public interface RegistroConsumoRepository extends JpaRepository<RegistroConsumo, String> {
	
	
	Optional<RegistroConsumo> findFirstByClvUsuarioAndEstadoOrderByFechaDescHoraDesc(
			String clvUsuario, String estado);

	Optional<RegistroConsumo> findByClvSesion(String clvSesion);

	boolean existsByClvSesion(String clvSesion);

	// ====================================================
	// HISTORIAL
	// ====================================================

	List<RegistroConsumo> findAllByOrderByFechaDescHoraDesc();

	@Query("""
			    SELECT

			    r.clvRegistro AS clvRegistro,

			    CONCAT(
			        u.nombreusu,' ',
			        u.apepatusu,' ',
			        u.apematusu
			    ) AS nombreUsuario,

			    u.matriculausu AS matriculaUsuario,

			    s.tokenQR AS tokenQR,

			    r.litrosSolicitados AS litrosSolicitados,

			    r.litrosReales AS litrosReales,

			    r.tiempoDispensacion AS tiempoDispensacion,

			    r.pulsosSensor AS pulsosSensor,

			    r.fecha AS fecha,

			    r.hora AS hora,

			    r.estado AS estado

			    FROM RegistroConsumo r

			    JOIN Usuario u
			        ON u.clvUsuario = r.clvUsuario

			    JOIN SesionQR s
			        ON s.clvSesion = r.clvSesion

			    ORDER BY r.fecha DESC, r.hora DESC
			""")
	List<HistorialConsumoDTO> obtenerHistorial();

	// ====================================================
	// TARJETAS DEL DASHBOARD
	// ====================================================

	@Query("""
			    SELECT
			        SUM(r.litrosReales)
			    FROM RegistroConsumo r
			    WHERE r.fecha BETWEEN :inicio AND :fin
			""")
	Double obtenerLitros(LocalDate inicio, LocalDate fin);

	@Query("""
			    SELECT
			        COUNT(r)
			    FROM RegistroConsumo r
			    WHERE r.fecha BETWEEN :inicio AND :fin
			""")
	Long obtenerLlenados(LocalDate inicio, LocalDate fin);

	@Query("""
			    SELECT
			        COUNT(DISTINCT r.clvUsuario)
			    FROM RegistroConsumo r
			    WHERE r.fecha BETWEEN :inicio AND :fin
			""")
	Long obtenerUsuarios(LocalDate inicio, LocalDate fin);
	
	
	@Query("""
		    SELECT
		        AVG(r.tiempoDispensacion)
		    FROM RegistroConsumo r
		    WHERE r.fecha BETWEEN :inicio AND :fin
		""")
		Double obtenerTiempoPromedio(LocalDate inicio, LocalDate fin);

	@Query("""
			SELECT

			HOUR(r.hora),

			SUM(r.litrosReales)

			FROM RegistroConsumo r

			WHERE r.fecha = :fecha

			GROUP BY HOUR(r.hora)

			ORDER BY HOUR(r.hora)

			""")
	List<Object[]> obtenerGraficaHoy(LocalDate fecha);

	@Query("""
			SELECT

			r.fecha,

			SUM(r.litrosReales)

			FROM RegistroConsumo r

			WHERE r.fecha BETWEEN :inicio AND :fin

			GROUP BY r.fecha

			ORDER BY r.fecha

			""")
	List<Object[]> obtenerGraficaSemana(LocalDate inicio, LocalDate fin);

	@Query("""
			SELECT

			DAY(r.fecha),

			SUM(r.litrosReales)

			FROM RegistroConsumo r

			WHERE YEAR(r.fecha)=:anio

			AND MONTH(r.fecha)=:mes

			GROUP BY DAY(r.fecha)

			ORDER BY DAY(r.fecha)

			""")
	List<Object[]> obtenerGraficaMes(int anio, int mes);

	@Query("""
			SELECT

			MONTH(r.fecha),

			SUM(r.litrosReales)

			FROM RegistroConsumo r

			WHERE YEAR(r.fecha)=:anio

			GROUP BY MONTH(r.fecha)

			ORDER BY MONTH(r.fecha)

			""")
	List<Object[]> obtenerGraficaAnio(int anio);
	
	@Query("""
			SELECT

			CONCAT(
			u.nombreusu,' ',
			u.apepatusu,' ',
			COALESCE(u.apematusu,'')
			),

			r.litrosReales,

			r.fecha,

			r.hora

			FROM RegistroConsumo r

			JOIN Usuario u
			ON u.clvUsuario = r.clvUsuario

			ORDER BY r.fecha DESC,
			r.hora DESC
			""")
			List<Object[]> obtenerUltimaActividad();
			

		    // ====================================================
		    // ESTADOS DE LAS DISPENSACIONES
		    // ====================================================

		    @Query("""
		        SELECT r.estado, COUNT(r)
		        FROM RegistroConsumo r
		        WHERE r.fecha BETWEEN :inicio AND :fin
		        GROUP BY r.estado
		    """)
		    List<Object[]> obtenerEstados(LocalDate inicio, LocalDate fin);


		    // ====================================================
		    // GRAFICA DE PERIODO PERSONALIZADO
		    // ====================================================

		    @Query("""
		        SELECT r.fecha, SUM(r.litrosReales)
		        FROM RegistroConsumo r
		        WHERE r.fecha BETWEEN :inicio AND :fin
		        GROUP BY r.fecha
		        ORDER BY r.fecha
		    """)
		    List<Object[]> obtenerGraficaPersonalizada(
		        LocalDate inicio,
		        LocalDate fin
		    );
	@Query("""
		SELECT
		    SUM(r.litrosReales)
		FROM RegistroConsumo r
		WHERE r.clvUsuario = :clvUsuario
	""")
	Double obtenerLitrosPorUsuario(String clvUsuario);

	@Query("""
		SELECT
		    COUNT(r)
		FROM RegistroConsumo r
		WHERE r.clvUsuario = :clvUsuario
	""")
	Long obtenerDispensacionesPorUsuario(String clvUsuario);

	@Query(value = """
		SELECT
		    CONVERT(CONCAT(r.fecha, ' ', r.hora), DATETIME)
		FROM registroconsumo r
		WHERE r.clv_usuario = :clvUsuario
		ORDER BY r.fecha DESC, r.hora DESC
		LIMIT 1
	""", nativeQuery = true)
	Optional<java.time.LocalDateTime> obtenerUltimaFechaPorUsuario(String clvUsuario);

}
