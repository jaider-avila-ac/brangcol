package co.brangcol.compras.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Escrituras de ordenes de compra
@Repository
public class OrdenCompraRepository {

	private final JdbcTemplate jdbc;

	public OrdenCompraRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String registrar(String json) {
		return jdbc.queryForObject("select compras.registrar_orden(?::jsonb)", String.class, json);
	}

	public void corregir(String codigo, String json) {
		jdbc.queryForObject("select 1 from compras.corregir_orden(?, ?::jsonb)", Integer.class, codigo, json);
	}

	public void anular(String codigo, String motivo) {
		jdbc.queryForObject("select 1 from compras.anular_orden(?, ?)", Integer.class, codigo, motivo);
	}

}
