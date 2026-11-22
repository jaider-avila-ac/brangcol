package co.brangcol.producto.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ExistenciaInicialRepository {

	private final JdbcTemplate jdbc;

	public ExistenciaInicialRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	// Queda como un ajuste de inventario inicial: movimiento con documento, no un numero suelto
	public String registrar(String bodega, String lineaJson) {
		return jdbc.queryForObject("select inventario.registrar_ajuste('INICIAL', ?, 'Inventario inicial', ?::jsonb)",
				String.class, bodega, "[" + lineaJson + "]");
	}

}
