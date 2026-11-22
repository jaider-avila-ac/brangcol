package co.brangcol.ventas.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Escrituras de ventas: todo pasa por las funciones de la base
@Repository
public class VentaRepository {

	private final JdbcTemplate jdbc;

	public VentaRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String registrar(String ventaJson) {
		return jdbc.queryForObject("select ventas.registrar_venta(?::jsonb)", String.class, ventaJson);
	}

	public void anular(String codigo, String motivo) {
		jdbc.queryForObject("select 1 from ventas.anular_venta(?, ?)", Integer.class, codigo, motivo);
	}

}
